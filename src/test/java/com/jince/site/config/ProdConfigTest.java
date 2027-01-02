package com.jince.site.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

/**
 * 确认线上配置（application-prod.yml）漏填环境变量时，网站会拒绝启动。
 * 否则「${ADMIN_PASSWORD}」这串文字会被当成真正的密码，任何人都能猜到。
 */
class ProdConfigTest {

	private static final String[] ALL_VARIABLES = {
			"ADMIN_USERNAME=someone",
			"ADMIN_PASSWORD=a-long-test-password",
			"SITE_BASE_URL=https://example.dev" };

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withInitializer(new ConfigDataApplicationContextInitializer())
		.withPropertyValues("spring.profiles.active=prod")
		.withUserConfiguration(PropertiesConfig.class);

	@Test
	@DisplayName("环境变量齐全时，能读到正确的值")
	void startsWhenAllVariablesAreSet() {
		contextRunner.withPropertyValues(ALL_VARIABLES).run(context -> {
			AppProperties properties = context.getBean(AppProperties.class);
			assertThat(properties.admin().username()).isEqualTo("someone");
			assertThat(properties.admin().password()).isEqualTo("a-long-test-password");
			assertThat(properties.site().baseUrl()).isEqualTo("https://example.dev");
		});
	}

	@Test
	@DisplayName("正式地址结尾多写了斜杠时，会自动去掉")
	void removesTrailingSlashFromBaseUrl() {
		contextRunner.withPropertyValues(ALL_VARIABLES)
			.withPropertyValues("SITE_BASE_URL=https://example.dev/")
			.run(context -> assertThat(context.getBean(AppProperties.class).site().baseUrl())
				.isEqualTo("https://example.dev"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "ADMIN_USERNAME", "ADMIN_PASSWORD", "SITE_BASE_URL" })
	@DisplayName("漏填任何一个环境变量，都不能启动")
	void failsWhenVariableIsMissing(String missing) {
		String[] others = Arrays.stream(ALL_VARIABLES)
			.filter(variable -> !variable.startsWith(missing + "="))
			.toArray(String[]::new);

		contextRunner.withPropertyValues(others).run(context -> assertThat(context).hasFailed());
	}

	@Test
	@DisplayName("登录用的 Cookie 叫 __session，否则经过 Firebase Hosting 时会被去掉，登录不了后台")
	void usesSessionCookieNameAllowedByFirebaseHosting() {
		contextRunner.withPropertyValues(ALL_VARIABLES)
			.run(context -> assertThat(context.getEnvironment().getProperty("server.servlet.session.cookie.name"))
				.isEqualTo("__session"));
	}

	@Configuration
	@EnableConfigurationProperties(AppProperties.class)
	static class PropertiesConfig {
	}

}
