package com.jince.site.dto;

import static java.util.Objects.requireNonNullElseGet;

import java.time.OffsetDateTime;

import com.jince.site.entity.Post;
import com.jince.site.entity.PostTranslation;
import com.jince.site.support.SiteLanguage;

/**
 * 公开页面显示用的文章。body 是 Markdown。
 */
public record PostView(String slug, LocalizedText title, LocalizedText summary, LocalizedText body,
		OffsetDateTime publishedAt, OffsetDateTime updatedAt) {

	public static PostView of(Post post, SiteLanguage language) {
		PostTranslation translation = requireNonNullElseGet(post.getTranslation(), PostTranslation::new);
		return new PostView(
				post.getSlug(),
				LocalizedText.of(language, translation.getTitle(), post.getTitle()),
				LocalizedText.of(language, translation.getSummary(), post.getSummary()),
				LocalizedText.of(language, translation.getBodyMd(), post.getBodyMd()),
				post.getPublishedAt(),
				post.getUpdatedAt());
	}

}
