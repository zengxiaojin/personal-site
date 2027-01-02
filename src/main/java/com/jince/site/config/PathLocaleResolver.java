package com.jince.site.config;

import java.util.Locale;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.LocaleResolver;

import com.jince.site.support.SiteLanguage;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 告诉 Spring 这次请求用哪种语言：由网址决定，不看浏览器的设置。管理后台只有中文。
 * 名字必须是 localeResolver，Spring 按这个名字来找。
 */
@Component("localeResolver")
public class PathLocaleResolver implements LocaleResolver {

	@Override
	public Locale resolveLocale(HttpServletRequest request) {
		// LanguageFilter 已经把 /zh 设成了网站的根目录
		String root = request.getContextPath();
		String path = LanguageFilter.originalPath(request).substring(root.length());
		if (path.equals("/admin") || path.startsWith("/admin/")) {
			return SiteLanguage.ZH.getLocale();
		}
		return SiteLanguage.fromPath(root).getLocale();
	}

	@Override
	public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
		throw new UnsupportedOperationException("语言由网址决定，不能另外设置");
	}

}
