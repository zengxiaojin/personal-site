# personal-site

曾进的个人网站：**[zengjin.dev](https://zengjin.dev)**。用来记录学到的东西、做过的东西和喜欢的东西，打算一直维护下去。

支持中文、日文和英文，可以在页头切换。文章、自我介绍等正文的翻译在管理后台填写，没有翻译的部分显示中文。

## 有什么

**公开页面**

| 网址 | 内容 |
|---|---|
| `/` | 首页：自我介绍、近况、最近的文章、作品、历程、喜欢的东西 |
| `/posts` | 文章，按年份排列。正文用 Markdown 写 |
| `/works` | 作品 |
| `/now` | 近况，以前的近况会留作存档 |
| `/journey` | 历程：人生时间线 |
| `/likes` | 喜欢的东西 |
| `/about` | 关于 |
| `/feed.xml` | 文章的订阅源（Atom 格式） |

默认是日文版，网址没有前缀，例如 `/about`。前面加上 `/zh` 是中文版，加上 `/en` 是英文版，例如 `/zh/about`。订阅源也一样：`/feed.xml`、`/zh/feed.xml`、`/en/feed.xml`。以前的日文网址 `/ja/…` 会自动跳到没有前缀的网址。

**管理后台**（`/admin`，需要登录）

在浏览器里写文章、更新近况，管理作品、历程、喜欢的东西，以及修改名字、自我介绍和联系方式。每个表单里都可以展开「日文」「英文」填写翻译，留空的项目会显示中文。改内容不需要改代码。

## 技术栈

| 分类 | 技术 |
|---|---|
| 语言 | Java 25 |
| 框架 | Spring Boot 4.0（Spring MVC、Spring Security、Bean Validation） |
| 页面 | Thymeleaf、HTML、CSS（没有使用前端框架） |
| 数据库 | PostgreSQL 18、MyBatis、Flyway |
| Markdown | commonmark-java |
| 构建 | Maven（Maven Wrapper） |
| 测试 | JUnit 5、Mockito、MockMvc、Testcontainers |
| 运行环境 | Docker、Docker Compose、GitHub Actions、Google Cloud Run、Neon |

## 在自己的电脑上运行

需要先装好 **Java 25** 和 **Docker Desktop**，并且让 Docker Desktop 保持运行。Maven 不用装。

```bash
./mvnw spring-boot:run
```

启动时会自动用 Docker 启动数据库，并执行建表脚本。启动后打开 <http://localhost:8080>。

- 管理后台：<http://localhost:8080/admin>
- 本地的登录账号写在 `src/main/resources/application-local.yml` 里，只在自己电脑上有效
- 数据库在 `localhost:15432`，账号见 `compose.yaml`，可以用 IntelliJ 的数据库工具连接查看

网站停止后，数据库会继续在 Docker 里运行，数据也会保留。想停掉数据库时：

```bash
docker compose stop
```

## 运行测试

```bash
./mvnw test
```

测试时会用 Docker 另外启动一个临时的 PostgreSQL，结束后自动删除，不会影响上面的开发用数据库。

## 放头像

把照片存成 `src/main/resources/static/images/avatar.jpg`（建议正方形，边长 300 像素左右），重新启动网站后，首页就会显示照片。没有照片时显示名字的第一个字。

## 代码结构

```
src/main/java/com/jince/site
├── PersonalSiteApplication.java   启动类
├── config        设置：登录和权限、语言、配置项
├── controller    接收请求，决定显示哪个页面
│   └── admin     管理后台的页面
├── service       业务逻辑
├── mapper        数据库读写的接口（MyBatis）
├── entity        和数据库表一一对应的类
├── form          管理后台表单的输入内容和校验规则
├── dto           页面显示用的数据
├── exception     自定义的异常
└── support       辅助类（日期显示、网站支持的语言）

src/main/resources
├── application.yml          所有环境共用的设置
├── application-local.yml    本地开发专用
├── application-prod.yml     线上专用
├── messages.properties      公开页面上的固定文字（中文）
├── messages_ja.properties   同上（日文）
├── messages_en.properties   同上（英文）
├── db/migration             建表脚本（Flyway）
├── mapper                   SQL（MyBatis 的 XML）
├── templates                页面模板（Thymeleaf）
└── static                   CSS、图标、图片
```

一次请求的流程：`Controller → Service → Mapper → 数据库`，再由 Controller 把数据交给模板生成页面。

## 修改表结构

不要改 `db/migration` 里已经执行过的脚本。需要改表时，新建下一个编号的脚本，例如 `V3__add_xxx.sql`，网站启动时会自动执行。

## 上线

网站运行在 **Google Cloud Run**（东京），数据库用 **Neon**（新加坡）。平时的流程是：

```
推送到 main → 自动测试 → 打包镜像 → 上传到镜像仓库 → 换成新版本 → 确认网站能打开
```

新版本启动失败时，访问不会切过去，旧版本继续运行。

### 第一次上线

1. 在 [Neon](https://neon.com) 新建项目：地区选 Singapore，PostgreSQL 选 18。然后复制连接地址（`postgresql://` 开头）。
2. 在 [Google Cloud](https://console.cloud.google.com) 新建项目并绑定结算账号，记下项目 ID。再到「结算 → 预算和提醒」设一个提醒。预算只会发通知，不会自动停止扣费。
3. 打开 [Cloud Shell](https://shell.cloud.google.com)，运行下面的命令，按提示粘贴连接地址，设置管理后台的账号：

   ```bash
   git clone https://github.com/zengxiaojin/personal-site.git
   cd personal-site
   bash deploy/setup-gcp.sh 项目ID
   ```

4. 按脚本最后的提示，在 GitHub 上添加 `GCP_PROJECT_ID` 和 `GCP_PROJECT_NUMBER` 两个变量。
5. 推送到 `main`，或者在 GitHub 的 Actions 页面重新运行最近一次 CI。

想换数据库或管理员密码时，再运行一次 `deploy/setup-gcp.sh`，不想改的项目直接按回车。

### 使用自己的域名

Cloud Run 自动生成的地址很长，所以在前面放了 **Firebase Hosting**，再接上自己的域名：

```
zengjin.dev → Firebase Hosting（https 证书、转发） → Cloud Run
```

Firebase Hosting 只负责把所有请求转发给 Cloud Run，设置在 `deploy/firebase/firebase.json`；`public` 文件夹必须存在，但故意留空，因为里面的文件会优先于网站的页面显示。

只需要做一次，以后推送到 `main` 不用重新设置：

1. 在 [Firebase](https://console.firebase.google.com) 新建项目的页面最下面，选择「将 Firebase 添加到 Google Cloud 项目」，选中现有的项目。加上以后不能完全移除。
2. 打开 [Cloud Shell](https://shell.cloud.google.com)，在 `personal-site` 文件夹里运行下面的命令。网站名字在整个 Firebase 里不能重复，最多 30 个字符：

   ```bash
   cd deploy/firebase
   firebase use 项目ID
   firebase hosting:sites:create 网站名字
   firebase target:apply hosting site 网站名字
   firebase deploy --only hosting
   ```

   这时已经可以用 `网站名字.web.app` 访问。

3. 在 Firebase 的 Hosting 页面给这个网站添加自定义网域 `zengjin.dev`，再到域名注册商 [Name.com](https://www.name.com) 添加它给出的两条记录，主机（Host）一栏留空：

   | 类型 | 值 | 作用 |
   |---|---|---|
   | A | `199.36.158.100` | 把域名指向 Firebase Hosting |
   | TXT | `hosting-site=zengjin-dev` | 证明域名是自己的，自动更新证书时也要用，不能删 |

4. Firebase 办好 https 证书后，在 Cloud Shell 把网站的正式地址改成新域名，RSS 里的链接会用到它：

   ```bash
   gcloud run services update personal-site --region=asia-northeast1 --project=项目ID \
     --update-env-vars=SITE_BASE_URL=https://zengjin.dev
   ```

域名每年要续费，下次到期是 2028 年 1 月 1 日。

### 环境变量

由 `deploy/setup-gcp.sh` 设置在 Cloud Run 上，换新版本时会沿用。带 * 的必须填，漏填时网站会拒绝启动。

| 环境变量 | 内容 |
|---|---|
| `SPRING_PROFILES_ACTIVE` | 镜像里已经设为 `prod` |
| `DATABASE_URL` * | 例：`jdbc:postgresql://主机名/数据库名?sslmode=require`。主机名不要带 `-pooler`，Flyway 需要直接连接 |
| `DATABASE_USERNAME` * | 数据库用户名 |
| `DATABASE_PASSWORD` * | 数据库密码，保存在 Secret Manager |
| `ADMIN_USERNAME` * | 管理后台的用户名 |
| `ADMIN_PASSWORD` * | 管理后台的密码，保存在 Secret Manager |
| `SITE_BASE_URL` * | 网站的正式地址，例：`https://example.dev` |
| `PORT` | 监听的端口，由 Cloud Run 指定，不设时为 8080 |

健康检查地址是 `/actuator/health`。它会查询数据库，不要用监控工具频繁访问，否则 Neon 无法休眠，会用光免费额度。

### 不依赖 Cloud Run

镜像可以在任何支持 Docker 的地方运行：用 `docker build -t personal-site .` 打包，再传入上面的环境变量。网站前面必须有 https，否则登录不了管理后台。

## 自动测试

代码推送到 GitHub 的 `main` 分支或发起 Pull Request 时，GitHub Actions 会自动运行全部测试，并确认 Docker 镜像能打包成功。推送到 `main` 时，通过后还会自动上线。设置在 `.github/workflows/ci.yml`。
