#!/usr/bin/env bash
#
# 第一次上线前的准备：在 Google Cloud 上建好网站需要的东西。
#
# 在 Cloud Shell（Google Cloud 网页自带的命令行）里运行：
#   bash deploy/setup-gcp.sh 项目ID
#
# 可以重复运行：已经建好的会跳过。以后想换数据库或管理员密码，也是再运行一次。
# 输入的密码只保存到 Google 的 Secret Manager，不会显示，也不会写进文件。

set -euo pipefail

REGION="asia-northeast1" # 东京
SERVICE="personal-site"
REPOSITORY="personal-site"
GITHUB_REPO="zengxiaojin/personal-site"
RUNTIME_ACCOUNT="site-runtime"      # 网站运行时使用的身份，只能读取两个密码
DEPLOY_ACCOUNT="github-deployer"    # GitHub Actions 部署时使用的身份
DATABASE_SECRET="database-password"
ADMIN_SECRET="admin-password"
RETRY_SECONDS="${RETRY_SECONDS:-10}"

step() { printf '\n==> %s\n' "$*"; }
fail() { printf '\n错误：%s\n' "$*" >&2; exit 1; }

# 刚建好的账号要过几秒才能使用，所以授权失败时多试几次
retry() {
	local attempt
	for attempt in 1 2 3 4 5 6; do
		if "$@" >/dev/null; then return 0; fi
		echo "    还没生效，${RETRY_SECONDS} 秒后再试（第 ${attempt} 次）"
		sleep "$RETRY_SECONDS"
	done
	fail "多次重试后仍然失败：$*"
}

# 把 Neon 给的连接地址拆成网站需要的三项。
# 输入：postgresql://用户名:密码@主机名/数据库名?sslmode=require
parse_database_url() {
	local input="$1"
	# 从 Neon 复制时，前后可能带有 psql 和引号
	input="${input#psql }"
	input="${input//[\'\" ]/}"

	local pattern='^postgres(ql)?://([^:/@]+):([^@/]+)@([^/:?]+)(:[0-9]+)?/([^?]+)'
	[[ "$input" =~ $pattern ]] || return 1

	DATABASE_USERNAME="${BASH_REMATCH[2]}"
	DATABASE_PASSWORD="${BASH_REMATCH[3]}"
	# 建表工具 Flyway 需要直接连接数据库，不能经过连接池，所以去掉主机名里的 -pooler
	local host="${BASH_REMATCH[4]/-pooler./.}"
	DATABASE_URL="jdbc:postgresql://${host}${BASH_REMATCH[5]}/${BASH_REMATCH[6]}?sslmode=require"
}

save_secret() {
	local name="$1" value="$2"
	gcloud secrets describe "$name" >/dev/null 2>&1 ||
		gcloud secrets create "$name" --replication-policy=automatic --quiet
	printf '%s' "$value" | gcloud secrets versions add "$name" --data-file=- --quiet
}

ask_settings() {
	local input repeated
	local keep="    已经上线过。直接按回车表示不修改。"

	# 先收齐并检查所有输入，最后才保存，避免中途出错时只保存了一半
	step "数据库"
	[[ "$SERVICE_EXISTS" == true ]] && echo "$keep"
	read -rsp "    粘贴 Neon 的连接地址（不会显示）：" input
	echo
	if [[ -n "$input" ]]; then
		parse_database_url "$input" || fail "连接地址的格式不对，应该以 postgresql:// 开头"
		ENV_VARS+=("DATABASE_URL=${DATABASE_URL}" "DATABASE_USERNAME=${DATABASE_USERNAME}")
	elif [[ "$SERVICE_EXISTS" == false ]]; then
		fail "第一次运行时必须填写数据库的连接地址"
	fi

	step "管理后台的登录账号"
	[[ "$SERVICE_EXISTS" == true ]] && echo "$keep"
	read -rp "    用户名：" input
	if [[ -n "$input" ]]; then
		[[ "$input" =~ ^[A-Za-z0-9._-]{3,}$ ]] || fail "用户名请用 3 个以上的英文字母、数字或 . _ -"
		ENV_VARS+=("ADMIN_USERNAME=${input}")
	elif [[ "$SERVICE_EXISTS" == false ]]; then
		fail "第一次运行时必须填写用户名"
	fi

	read -rsp "    密码（至少 16 位，不会显示）：" input
	echo
	if [[ -n "$input" ]]; then
		((${#input} >= 16)) || fail "密码太短。登录页对所有人公开，请用密码管理器生成 16 位以上的随机密码"
		# 加密算法 BCrypt 最多只支持 72 字节
		(($(printf '%s' "$input" | wc -c) <= 72)) || fail "密码太长，最多 72 字节"
		read -rsp "    再输入一次密码：" repeated
		echo
		[[ "$input" == "$repeated" ]] || fail "两次输入的密码不一样"
		ADMIN_PASSWORD="$input"
	elif [[ "$SERVICE_EXISTS" == false ]]; then
		fail "第一次运行时必须填写密码"
	fi
}

save_passwords() {
	step "把密码保存到 Secret Manager"
	if [[ -n "$DATABASE_PASSWORD" ]]; then save_secret "$DATABASE_SECRET" "$DATABASE_PASSWORD"; fi
	if [[ -n "$ADMIN_PASSWORD" ]]; then save_secret "$ADMIN_SECRET" "$ADMIN_PASSWORD"; fi
}

create_registry() {
	step "镜像仓库"
	gcloud artifacts repositories describe "$REPOSITORY" --location="$REGION" >/dev/null 2>&1 ||
		gcloud artifacts repositories create "$REPOSITORY" --location="$REGION" \
			--repository-format=docker --quiet

	# 只留最近 3 个版本，避免超过每月 0.5 GB 的免费额度
	local policy
	policy="$(mktemp)"
	cat >"$policy" <<'JSON'
[
  {"name": "delete-old", "action": {"type": "Delete"}, "condition": {"tagState": "any", "olderThan": "1d"}},
  {"name": "keep-recent", "action": {"type": "Keep"}, "mostRecentVersions": {"keepCount": 3}}
]
JSON
	gcloud artifacts repositories set-cleanup-policies "$REPOSITORY" --location="$REGION" \
		--policy="$policy" --quiet >/dev/null
	rm -f "$policy"
}

create_accounts() {
	step "网站和 GitHub 使用的身份"
	local name
	for name in "$RUNTIME_ACCOUNT" "$DEPLOY_ACCOUNT"; do
		gcloud iam service-accounts describe "${name}@${ACCOUNT_DOMAIN}" >/dev/null 2>&1 ||
			gcloud iam service-accounts create "$name" --quiet
	done
}

grant_runtime_permissions() {
	step "允许网站读取两个密码"
	local name
	for name in "$DATABASE_SECRET" "$ADMIN_SECRET"; do
		retry gcloud secrets add-iam-policy-binding "$name" --quiet \
			--role=roles/secretmanager.secretAccessor \
			--member="serviceAccount:${RUNTIME_ACCOUNT}@${ACCOUNT_DOMAIN}"
	done
}

create_or_update_service() {
	step "Cloud Run 服务"
	# 平时没人访问就关掉（min 0），最多只开一个（max 1），防止费用失控
	local options=(
		--region="$REGION"
		--service-account="${RUNTIME_ACCOUNT}@${ACCOUNT_DOMAIN}"
		--update-secrets="DATABASE_PASSWORD=${DATABASE_SECRET}:latest,ADMIN_PASSWORD=${ADMIN_SECRET}:latest"
		--memory=1Gi --cpu=1 --cpu-boost
		--min-instances=0 --max-instances=1
		--quiet
	)
	# 只在第一次设置网址，以后换成自己的域名时不会被改回来
	if [[ "$SERVICE_EXISTS" == false ]]; then ENV_VARS+=("SITE_BASE_URL=${SITE_URL}"); fi
	if ((${#ENV_VARS[@]} > 0)); then
		options+=(--update-env-vars="$(IFS=,; echo "${ENV_VARS[*]}")")
	fi

	if [[ "$SERVICE_EXISTS" == true ]]; then
		# 已经上线过：只更新设置，不动正在运行的镜像
		gcloud run services update "$SERVICE" "${options[@]}"
	else
		# 先放一个 Google 的示例页面占位，第一次自动部署时会换成真正的网站
		# 让所有人都能访问。不用 --allow-unauthenticated，因为项目属于某个组织时，组织的默认规则会拦住它
		gcloud run deploy "$SERVICE" --image=us-docker.pkg.dev/cloudrun/container/hello \
			--no-invoker-iam-check "${options[@]}"
	fi
}

connect_github() {
	step "允许 GitHub Actions 部署（不需要保存密钥）"
	gcloud iam workload-identity-pools describe github --location=global >/dev/null 2>&1 ||
		gcloud iam workload-identity-pools create github --location=global \
			--display-name="GitHub Actions" --quiet

	# 只接受这个仓库的 main 分支，其他仓库和分支都不能部署
	gcloud iam workload-identity-pools providers describe personal-site --location=global \
		--workload-identity-pool=github >/dev/null 2>&1 ||
		gcloud iam workload-identity-pools providers create-oidc personal-site --location=global \
			--workload-identity-pool=github --quiet \
			--issuer-uri="https://token.actions.githubusercontent.com" \
			--attribute-mapping="google.subject=assertion.sub,attribute.repository=assertion.repository,attribute.ref=assertion.ref" \
			--attribute-condition="assertion.repository == '${GITHUB_REPO}' && assertion.ref == 'refs/heads/main'"

	local pool="projects/${PROJECT_NUMBER}/locations/global/workloadIdentityPools/github"
	local deployer="${DEPLOY_ACCOUNT}@${ACCOUNT_DOMAIN}"

	retry gcloud iam service-accounts add-iam-policy-binding "$deployer" --quiet \
		--role=roles/iam.workloadIdentityUser \
		--member="principalSet://iam.googleapis.com/${pool}/attribute.repository/${GITHUB_REPO}"
	# 上传镜像
	retry gcloud artifacts repositories add-iam-policy-binding "$REPOSITORY" --location="$REGION" --quiet \
		--role=roles/artifactregistry.writer --member="serviceAccount:${deployer}"
	# 更新 Cloud Run 服务
	retry gcloud projects add-iam-policy-binding "$PROJECT_ID" --quiet --condition=None \
		--role=roles/run.developer --member="serviceAccount:${deployer}"
	# 让新版本以网站自己的身份运行
	retry gcloud iam service-accounts add-iam-policy-binding "${RUNTIME_ACCOUNT}@${ACCOUNT_DOMAIN}" --quiet \
		--role=roles/iam.serviceAccountUser --member="serviceAccount:${deployer}"
}

main() {
	local project="${1:-}"
	[[ -n "$project" ]] || fail "请写上项目 ID，例：bash deploy/setup-gcp.sh my-project-123456"
	PROJECT_ID="$project"
	# 只在这个脚本里指定项目，不改动 gcloud 的默认设置
	export CLOUDSDK_CORE_PROJECT="$PROJECT_ID"
	ENV_VARS=()
	DATABASE_PASSWORD=""
	ADMIN_PASSWORD=""

	step "开启需要的 Google Cloud 功能（第一次大约 1 分钟）"
	gcloud services enable cloudresourcemanager.googleapis.com run.googleapis.com \
		artifactregistry.googleapis.com secretmanager.googleapis.com \
		iam.googleapis.com iamcredentials.googleapis.com sts.googleapis.com --quiet

	PROJECT_NUMBER="$(gcloud projects describe "$PROJECT_ID" --format='value(projectNumber)')"
	[[ -n "$PROJECT_NUMBER" ]] || fail "找不到项目 ${PROJECT_ID}"
	ACCOUNT_DOMAIN="${PROJECT_ID}.iam.gserviceaccount.com"
	SITE_URL="https://${SERVICE}-${PROJECT_NUMBER}.${REGION}.run.app"

	SERVICE_EXISTS=false
	if gcloud run services describe "$SERVICE" --region="$REGION" >/dev/null 2>&1; then
		SERVICE_EXISTS=true
	fi

	ask_settings
	save_passwords
	create_registry
	create_accounts
	grant_runtime_permissions
	create_or_update_service
	connect_github

	step "准备完成"
	cat <<EOF

最后一步：打开 https://github.com/${GITHUB_REPO}/settings/variables/actions
点 New repository variable，添加下面两个变量（不是密码，可以公开）：

  GCP_PROJECT_ID       ${PROJECT_ID}
  GCP_PROJECT_NUMBER   ${PROJECT_NUMBER}

之后把代码推送到 main 分支，就会自动上线到：
  ${SITE_URL}
EOF
}

# 被测试脚本引用时，只加载函数，不执行
if [[ "${BASH_SOURCE[0]}" == "$0" ]]; then
	main "$@"
fi
