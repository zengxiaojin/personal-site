package com.jince.site;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * 用线上配置真正启动网站，确认跳转地址里不带域名。
 * Firebase Hosting 转发时不会告诉网站访问者用的是哪个域名，
 * 跳转地址里写了域名的话，访问者会被带到 Cloud Run 的长地址。
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = {
		"ADMIN_USERNAME=someone",
		"ADMIN_PASSWORD=a-long-test-password",
		"SITE_BASE_URL=https://example.dev" })
@ActiveProfiles("prod")
@Import(TestcontainersConfiguration.class)
class ProdRedirectTest {

	@Value("${local.server.port}")
	private int port;

	@Test
	@DisplayName("没有登录时打开后台，跳到登录页后仍然留在原来的域名")
	void redirectToLoginKeepsCurrentDomain() throws Exception {
		HttpResponse<Void> response = open("/admin");

		// 303 和 302 一样是跳转，并且要求浏览器用 GET 打开新地址
		assertThat(response.statusCode()).isEqualTo(303);
		assertThat(response.headers().firstValue("Location")).hasValue("/admin/login");
	}

	@Test
	@DisplayName("打开日文以前的网址，跳转后仍然留在原来的域名")
	void redirectFromOldJapaneseUrlKeepsCurrentDomain() throws Exception {
		assertThat(open("/ja/about").headers().firstValue("Location")).hasValue("/about");
	}

	private HttpResponse<Void> open(String path) throws Exception {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
			.header("X-Forwarded-Proto", "https")
			.build();

		// HttpClient 默认不会自动跳转，可以直接看到跳转地址
		try (HttpClient client = HttpClient.newHttpClient()) {
			return client.send(request, HttpResponse.BodyHandlers.discarding());
		}
	}

}
