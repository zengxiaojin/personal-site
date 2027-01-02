package com.jince.site;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

/**
 * 确认三种语言的文字一一对应。以后加了中文却忘记翻译时，这里会失败。
 */
class MessagesTest {

	@ParameterizedTest
	@ValueSource(strings = { "messages_ja.properties", "messages_en.properties" })
	@DisplayName("日文、英文和中文的条目完全一致，没有漏翻")
	void hasSameKeysAsChinese(String file) throws IOException {
		assertThat(keysOf(file)).isEqualTo(keysOf("messages.properties"));
	}

	private static Set<String> keysOf(String file) throws IOException {
		EncodedResource resource = new EncodedResource(new ClassPathResource(file), StandardCharsets.UTF_8);
		return PropertiesLoaderUtils.loadProperties(resource).stringPropertyNames();
	}

}
