package com.jince.site;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;

/**
 * 404 页的语言测试。
 * 错误页是服务器内部再转发一次才显示的，MockMvc 不会做这一步，所以要真正启动网站。
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class LanguageErrorPageTest {

	@Value("${local.server.port}")
	private int port;

	@ParameterizedTest
	@CsvSource({ "/nope, 没有找到这个页面, /posts", "/ja/nope, ページが見つかりません, /ja/posts",
			"/en/nope, Page not found, /en/posts" })
	@DisplayName("网址不存在时，404 页的文字和链接留在当前语言")
	void notFoundPageStaysInCurrentLanguage(String path, String title, String expectedLink) throws Exception {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
			.header("Accept", "text/html")
			.build();

		try (HttpClient client = HttpClient.newHttpClient()) {
			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

			assertThat(response.statusCode()).isEqualTo(404);
			assertThat(response.body()).contains(title).contains("href=\"" + expectedLink + "\"")
				// 不存在的页面没有其他语言版本，不能告诉搜索引擎有
				.doesNotContain("rel=\"alternate\" hreflang");
		}
	}

}
