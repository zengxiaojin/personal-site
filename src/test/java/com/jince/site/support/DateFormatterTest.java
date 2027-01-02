package com.jince.site.support;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Locale;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.jince.site.config.AppProperties;

/**
 * 日期显示的测试。
 */
class DateFormatterTest {

	private final DateFormatter dates = new DateFormatter(
			new AppProperties(new AppProperties.Site("https://example.dev", ZoneId.of("Asia/Tokyo")), null));

	@ParameterizedTest
	@CsvSource({ "zh-CN, 2026年11月", "ja, 2026年11月", "en, Nov 2026" })
	@DisplayName("年月按语言换成习惯的写法")
	void yearMonthFollowsLanguage(String language, String expected) {
		OffsetDateTime time = OffsetDateTime.parse("2026-11-16T03:00:00Z");

		assertThat(dates.yearMonth(time, Locale.forLanguageTag(language))).isEqualTo(expected);
	}

}
