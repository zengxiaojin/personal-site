package com.jince.site.dto;

import static java.util.Objects.requireNonNullElseGet;

import com.jince.site.entity.JourneyEntry;
import com.jince.site.entity.JourneyEntryTranslation;
import com.jince.site.support.SiteLanguage;

/**
 * 公开页面显示用的历程。
 */
public record JourneyView(Integer year, Integer month, LocalizedText title, LocalizedText description) {

	public static JourneyView of(JourneyEntry entry, SiteLanguage language) {
		JourneyEntryTranslation translation = requireNonNullElseGet(entry.getTranslation(),
				JourneyEntryTranslation::new);
		return new JourneyView(
				entry.getYear(),
				entry.getMonth(),
				LocalizedText.of(language, translation.getTitle(), entry.getTitle()),
				LocalizedText.of(language, translation.getDescription(), entry.getDescription()));
	}

}
