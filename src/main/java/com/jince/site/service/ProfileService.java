package com.jince.site.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jince.site.dto.ProfileView;
import com.jince.site.entity.Profile;
import com.jince.site.entity.ProfileTranslation;
import com.jince.site.form.ProfileForm;
import com.jince.site.mapper.ProfileMapper;
import com.jince.site.support.SiteLanguage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 个人信息的业务逻辑。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {

	private final ProfileMapper profileMapper;

	/** 公开页面用的个人信息 */
	public ProfileView get(SiteLanguage language) {
		return ProfileView.of(profileMapper.findWithTranslation(language), language);
	}

	/** 编辑用的表单，包括已经填好的翻译 */
	public ProfileForm getForm() {
		ProfileForm form = ProfileForm.from(profileMapper.find());
		for (SiteLanguage language : SiteLanguage.translated()) {
			ProfileTranslation translation = profileMapper.findTranslation(language);
			if (translation != null) {
				form.getTranslations().put(language, ProfileForm.Translation.from(translation));
			}
		}
		return form;
	}

	@Transactional
	public void update(ProfileForm form) {
		Profile profile = profileMapper.find();
		form.applyTo(profile);
		profileMapper.update(profile);
		saveTranslations(form);
		log.info("个人信息已更新");
	}

	/**
	 * 保存翻译：先全部删除，再把填了内容的语言重新写进去。
	 */
	private void saveTranslations(ProfileForm form) {
		profileMapper.deleteTranslations();
		for (SiteLanguage language : SiteLanguage.translated()) {
			ProfileForm.Translation translation = form.getTranslations().get(language);
			if (!translation.isEmpty()) {
				profileMapper.insertTranslation(language, translation.toEntity());
			}
		}
	}

}
