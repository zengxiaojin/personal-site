package com.jince.site.dto;

import java.util.function.UnaryOperator;

import org.springframework.web.util.HtmlUtils;

import com.jince.site.support.SiteLanguage;

/**
 * 页面上显示的一段文字：有翻译时是翻译，没有时是中文原文。
 *
 * @param text 显示的文字。原文和翻译都没有时是 null
 * @param lang 日文、英文页上显示中文原文时是 zh-CN，写进 HTML 的 lang 属性，
 *             浏览器会用中文字体显示，读屏软件也会用中文读。其他时候是 null
 */
public record LocalizedText(String text, String lang) {

	private static final String CHINESE = SiteLanguage.ZH.getLocale().toLanguageTag();

	public static LocalizedText of(SiteLanguage language, String translated, String chinese) {
		if (hasText(translated)) {
			return new LocalizedText(translated, null);
		}
		boolean isFallback = language != SiteLanguage.ZH && hasText(chinese);
		return new LocalizedText(chinese, isFallback ? CHINESE : null);
	}

	/** 换一种写法，语言不变。例如把 Markdown 转成 HTML */
	public LocalizedText map(UnaryOperator<String> converter) {
		return new LocalizedText(converter.apply(text), lang);
	}

	/** 放在一句话中间时用的 HTML：需要时加上带 lang 的标签，特殊字符已经处理过 */
	public String toInlineHtml() {
		String escaped = HtmlUtils.htmlEscape(text, "UTF-8");
		return lang == null ? escaped : "<span lang=\"" + lang + "\">" + escaped + "</span>";
	}

	private static boolean hasText(String value) {
		return value != null && !value.isBlank();
	}

}
