package com.jince.site.support;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 网站支持的语言，以及各自的网址前缀。
 */
@Getter
@RequiredArgsConstructor
public enum SiteLanguage {

	ZH("", Locale.SIMPLIFIED_CHINESE, "中", "中文", "中文"),
	JA("/ja", Locale.JAPANESE, "日", "日本語", "日文"),
	EN("/en", Locale.ENGLISH, "EN", "English", "英文");

	private final String prefix;

	private final Locale locale;

	/** 切换按钮上显示的字 */
	private final String label;

	/** 完整的名字，鼠标停在按钮上时显示，读屏软件也会读 */
	private final String fullName;

	/** 管理后台里显示的名字 */
	private final String adminName;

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

	/**
	 * 从 Spring 判断好的语言（见 PathLocaleResolver）找到对应的一项。
	 */
	public static SiteLanguage of(Locale locale) {
		for (SiteLanguage language : values()) {
			if (language.locale.equals(locale)) {
				return language;
			}
		}
		return ZH;
	}

	/**
	 * 需要翻译的语言：中文是原文，其他都要翻译。
	 */
	public static List<SiteLanguage> translated() {
		return Arrays.stream(values()).filter(language -> language != ZH).toList();
	}

	/**
	 * 给每种需要翻译的语言各准备一份空白的翻译，供管理后台的表单使用。
	 */
	public static <T> Map<SiteLanguage, T> blankTranslations(Supplier<T> blank) {
		Map<SiteLanguage, T> translations = new EnumMap<>(SiteLanguage.class);
		for (SiteLanguage language : translated()) {
			translations.put(language, blank.get());
		}
		return translations;
	}

	/** 语言代码：zh、ja、en。用在翻译表的 language 列和 hreflang 里 */
	public String getCode() {
		return locale.getLanguage();
	}

}
