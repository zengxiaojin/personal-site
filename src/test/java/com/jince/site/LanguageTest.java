package com.jince.site;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 语言切换的测试：网址开头的 /zh、/en 决定语言，没有前缀时是日文。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class LanguageTest {

	@Autowired
	private MockMvc mockMvc;

	@ParameterizedTest
	@CsvSource({ "/about, /posts", "/zh/about, /zh/posts", "/en/about, /en/posts" })
	@DisplayName("页面里的链接留在当前语言")
	void linksStayInCurrentLanguage(String path, String expectedLink) throws Exception {
		mockMvc.perform(get(path))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("href=\"" + expectedLink + "\"")));
	}

	@Test
	@DisplayName("只写 /zh 时，跳到中文首页 /zh/")
	void redirectsToLanguageHome() throws Exception {
		mockMvc.perform(get("/zh"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/zh/"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "/japan", "/zhang" })
	@DisplayName("碰巧以 ja、zh 开头的网址，不当作语言")
	void similarPathIsNotLanguage(String path) throws Exception {
		mockMvc.perform(get(path))
			.andExpect(status().isNotFound());
	}

	@ParameterizedTest
	@CsvSource({ "/zh/admin, /zh/admin/login", "/en/admin/posts, /en/admin/login" })
	@DisplayName("加上语言前缀，也不能绕过后台的登录")
	void languagePrefixDoesNotBypassLogin(String path, String loginPage) throws Exception {
		mockMvc.perform(get(path))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl(loginPage));
	}

	@ParameterizedTest
	@CsvSource({ "/about, 自己紹介", "/zh/about, 关于", "/en/about, About" })
	@DisplayName("页面上的文字按网址换成对应的语言")
	void showsTextInCurrentLanguage(String path, String title) throws Exception {
		mockMvc.perform(get(path))
			.andExpect(content().string(containsString(title + "</h1>")));
	}

	@ParameterizedTest
	@CsvSource({ "/posts/hello, ja", "/zh/posts/hello, zh-CN", "/en/posts/hello, en" })
	@DisplayName("切换按钮指向同一个页面的另外两种语言")
	void switcherLinksToSamePageInOtherLanguages(String path, String language) throws Exception {
		mockMvc.perform(get(path))
			.andExpect(content().string(containsString("<html lang=\"" + language + "\"")))
			.andExpect(content().string(containsString("href=\"/posts/hello\"")))
			.andExpect(content().string(containsString("href=\"/zh/posts/hello\"")))
			.andExpect(content().string(containsString("href=\"/en/posts/hello\"")));
	}

	@ParameterizedTest
	@CsvSource({ "/ja, /", "/ja/, /", "/ja/about, /about", "/ja/posts/hello?from=mail, /posts/hello?from=mail",
			"/ja/admin, /admin", "/ja//example.com/a, /example.com/a" })
	@DisplayName("日文以前的网址 /ja/… 跳到现在没有前缀的网址，并且不会跳到别的网站")
	void oldJapaneseUrlsRedirectToNewOnes(String oldUrl, String newUrl) throws Exception {
		mockMvc.perform(get(URI.create(oldUrl)))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl(newUrl));
	}

}
