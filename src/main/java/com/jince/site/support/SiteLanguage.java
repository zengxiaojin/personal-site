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

	ZH("", Locale.SIMPLIFIED_CHINESE, "中", "中文"),
	JA("/ja", Locale.JAPANESE, "日", "日本語"),
	EN("/en", Locale.ENGLISH, "EN", "English");

	private final String prefix;

	private final Locale locale;

	/** 切换按钮上显示的字 */
	private final String label;

	/** 完整的名字，鼠标停在按钮上时显示，读屏软件也会读 */
	private final String fullName;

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