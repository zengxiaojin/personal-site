package com.jince.site.support;

import java.util.Locale;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 网站支持的语言，以及各自的网址前缀。
 */
@Getter
@RequiredArgsConstructor
public enum SiteLanguage {

	ZH("", Locale.SIMPLIFIED_CHINESE),
	JA("/ja", Locale.JAPANESE),
	EN("/en", Locale.ENGLISH);

	private final String prefix;

	private final Locale locale;

	/**
	 * 从网址判断语言：/ja/about 是日文，/about 是中文。
	 */
	public static SiteLanguage fromPath(String path) {
		// 让每种语言轮流检查
		for (SiteLanguage language : values()) {
			// 中文没有前缀，不用检查，直接看下一种
			if (language == ZH) {
				continue;
			}
			// 网址正好是 /ja 或 /en
			if (path.equals(language.prefix)) {
				return language;
			}
			// 网址以 /ja/ 或 /en/ 开头
			if (path.startsWith(language.prefix + "/")) {
				return language;
			}
		}
		// 都不符合，就是中文
		return ZH;
	}

}