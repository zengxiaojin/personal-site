package com.jince.site.form;

import java.util.Map;

import com.jince.site.entity.Post;
import com.jince.site.entity.PostStatus;
import com.jince.site.entity.PostTranslation;
import com.jince.site.support.SiteLanguage;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理后台里文章表单的输入内容。
 */
@Data
public class PostForm {

	@NotBlank(message = "请填写网址名")
	@Size(max = 100, message = "网址名不能超过 100 个字符")
	@Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*", message = "只能用小写英文字母、数字和连字符，例如 my-first-post")
	private String slug;

	@NotBlank(message = "请填写标题")
	@Size(max = 200, message = "标题不能超过 200 个字")
	private String title;

	@Size(max = 500, message = "摘要不能超过 500 个字")
	private String summary;

	@NotBlank(message = "请填写正文")
	private String bodyMd;

	@NotNull(message = "请选择状态")
	private PostStatus status = PostStatus.DRAFT;

	/** 日文和英文的翻译，都可以不填 */
	private Map<SiteLanguage, @Valid Translation> translations = SiteLanguage.blankTranslations(Translation::new);

	public static PostForm from(Post post) {
		PostForm form = new PostForm();
		form.setSlug(post.getSlug());
		form.setTitle(post.getTitle());
		form.setSummary(post.getSummary());
		form.setBodyMd(post.getBodyMd());
		form.setStatus(post.getStatus());
		return form;
	}

	public void applyTo(Post post) {
		post.setSlug(slug);
		post.setTitle(title);
		post.setSummary(summary);
		post.setBodyMd(bodyMd);
		post.setStatus(status);
	}

	/**
	 * 文章的一种语言的翻译。留空的项目会显示中文。
	 */
	@Data
	public static class Translation {

		@Size(max = 200, message = "标题不能超过 200 个字")
		private String title;

		@Size(max = 500, message = "摘要不能超过 500 个字")
		private String summary;

		private String bodyMd;

		public static Translation from(PostTranslation entity) {
			Translation translation = new Translation();
			translation.setTitle(entity.getTitle());
			translation.setSummary(entity.getSummary());
			translation.setBodyMd(entity.getBodyMd());
			return translation;
		}

		public PostTranslation toEntity() {
			PostTranslation entity = new PostTranslation();
			entity.setTitle(title);
			entity.setSummary(summary);
			entity.setBodyMd(bodyMd);
			return entity;
		}

		/** 一项都没填 */
		public boolean isEmpty() {
			return title == null && summary == null && bodyMd == null;
		}

	}

}
