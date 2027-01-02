package com.jince.site.controller;

import java.util.Locale;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.jince.site.config.AppProperties;
import com.jince.site.config.LanguageFilter;
import com.jince.site.dto.ProfileView;
import com.jince.site.service.ProfileService;
import com.jince.site.support.SiteLanguage;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

/**
 * 所有页面共用的处理。
 */
@ControllerAdvice
@RequiredArgsConstructor
public class SiteModelAdvice {

	private static final String AVATAR_URL = "/images/avatar.jpg";

	private final ProfileService profileService;

	private final AppProperties properties;

	/** 头像照片放在 static/images/avatar.jpg。没有照片时页面上显示名字的第一个字 */
	private final boolean hasAvatar = new ClassPathResource("static" + AVATAR_URL).exists();

	/**
	 * 每个页面的页头和页脚都要用到名字等信息，所以统一放进来。
	 */
	@ModelAttribute("profile")
	public ProfileView profile(Locale locale) {
		return profileService.get(SiteLanguage.of(locale));
	}

	@ModelAttribute("avatarUrl")
	public String avatarUrl() {
		return hasAvatar ? AVATAR_URL : null;
	}

	/**
	 * 页头的语言切换按钮。
	 */
	@ModelAttribute("languages")
	public SiteLanguage[] languages() {
		return SiteLanguage.values();
	}

	/**
	 * 网站的正式地址，hreflang 里要写完整的网址。
	 */
	@ModelAttribute("siteUrl")
	public String siteUrl() {
		return properties.site().baseUrl();
	}

	/**
	 * 去掉语言前缀后的网址：/ja/about 和 /en/about 都是 /about。
	 * 切换按钮在它前面加上各自的前缀，就能打开同一个页面的其他语言版本。
	 */
	@ModelAttribute("pagePath")
	public String pagePath(HttpServletRequest request) {
		String path = LanguageFilter.originalPath(request);
		return path.substring(SiteLanguage.fromPath(path).getPrefix().length());
	}

	/**
	 * 表单里输入的文字去掉首尾空格；什么都没填时按「没有值」处理。
	 */
	@InitBinder
	public void trimStrings(WebDataBinder binder) {
		binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
	}

}
