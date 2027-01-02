package com.jince.site.dto;

import static java.util.Objects.requireNonNullElseGet;

import com.jince.site.entity.LikeItem;
import com.jince.site.entity.LikeItemTranslation;
import com.jince.site.support.SiteLanguage;

/**
 * 公开页面显示用的「喜欢的东西」。
 */
public record LikeView(LocalizedText category, LocalizedText title, LocalizedText note, String url) {

	public static LikeView of(LikeItem item, SiteLanguage language) {
		LikeItemTranslation translation = requireNonNullElseGet(item.getTranslation(), LikeItemTranslation::new);
		return new LikeView(
				LocalizedText.of(language, translation.getCategory(), item.getCategory()),
				LocalizedText.of(language, translation.getTitle(), item.getTitle()),
				LocalizedText.of(language, translation.getNote(), item.getNote()),
				item.getUrl());
	}

}
