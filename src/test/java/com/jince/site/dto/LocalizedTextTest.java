package com.jince.site.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.jince.site.support.SiteLanguage;

/**
 * 「有翻译用翻译，没有就用中文」的规则的测试。
 */
class LocalizedTextTest {

	@Test
	@DisplayName("有翻译时用翻译，不加语言标记")
	void usesTranslation() {
		assertThat(LocalizedText.of(SiteLanguage.JA, "日本語", "中文")).isEqualTo(new LocalizedText("日本語", null));
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "", "  " })
	@DisplayName("没有翻译时用中文，并标明是中文")
	void fallsBackToChinese(String translated) {
		assertThat(LocalizedText.of(SiteLanguage.EN, translated, "中文")).isEqualTo(new LocalizedText("中文", "zh-CN"));
	}

	@Test
	@DisplayName("中文页本来就是中文，不加标记")
	void chinesePageNeedsNoMark() {
		assertThat(LocalizedText.of(SiteLanguage.ZH, null, "中文")).isEqualTo(new LocalizedText("中文", null));
	}

	@Test
	@DisplayName("中文和翻译都没有时，什么都不显示，也不加标记")
	void staysEmptyWhenNothingIsWritten() {
		assertThat(LocalizedText.of(SiteLanguage.JA, null, null)).isEqualTo(new LocalizedText(null, null));
	}

	@Test
	@DisplayName("放进句子中间时，处理特殊字符，需要时加上语言标记")
	void convertsToInlineHtml() {
		assertThat(new LocalizedText("<b>曾进</b>", "zh-CN").toInlineHtml())
			.isEqualTo("<span lang=\"zh-CN\">&lt;b&gt;曾进&lt;/b&gt;</span>");
		assertThat(new LocalizedText("曾进", null).toInlineHtml()).isEqualTo("曾进");
	}

}
