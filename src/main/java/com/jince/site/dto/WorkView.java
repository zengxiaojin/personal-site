package com.jince.site.dto;

import static java.util.Objects.requireNonNullElseGet;

import com.jince.site.entity.Work;
import com.jince.site.entity.WorkTranslation;
import com.jince.site.support.SiteLanguage;

/**
 * 公开页面显示用的作品。body 是 Markdown。
 */
public record WorkView(String slug, LocalizedText title, LocalizedText summary, LocalizedText body, String siteUrl,
		String repoUrl, Integer year) {

	public static WorkView of(Work work, SiteLanguage language) {
		WorkTranslation translation = requireNonNullElseGet(work.getTranslation(), WorkTranslation::new);
		return new WorkView(
				work.getSlug(),
				LocalizedText.of(language, translation.getTitle(), work.getTitle()),
				LocalizedText.of(language, translation.getSummary(), work.getSummary()),
				LocalizedText.of(language, translation.getBodyMd(), work.getBodyMd()),
				work.getSiteUrl(),
				work.getRepoUrl(),
				work.getYear());
	}

}
