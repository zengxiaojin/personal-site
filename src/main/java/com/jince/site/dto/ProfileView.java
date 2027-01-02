package com.jince.site.dto;

import static java.util.Objects.requireNonNullElseGet;

import com.jince.site.entity.Profile;
import com.jince.site.entity.ProfileTranslation;
import com.jince.site.support.SiteLanguage;

/**
 * 公开页面显示用的个人信息。
 */
public record ProfileView(LocalizedText name, LocalizedText intro, LocalizedText about, String email,
		String githubUrl) {

	public static ProfileView of(Profile profile, SiteLanguage language) {
		ProfileTranslation translation = requireNonNullElseGet(profile.getTranslation(), ProfileTranslation::new);
		return new ProfileView(
				LocalizedText.of(language, translation.getName(), profile.getName()),
				LocalizedText.of(language, translation.getIntro(), profile.getIntro()),
				LocalizedText.of(language, translation.getAboutMd(), profile.getAboutMd()),
				profile.getEmail(),
				profile.getGithubUrl());
	}

}
