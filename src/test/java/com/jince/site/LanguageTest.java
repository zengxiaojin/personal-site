package com.jince.site;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 语言切换的测试：网址开头的 /ja、/en 决定语言。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class LanguageTest {

	@Autowired
	private MockMvc mockMvc;

	@ParameterizedTest
	@CsvSource({ "/about, /posts", "/ja/about, /ja/posts", "/en/about, /en/posts" })
	@DisplayName("页面里的链接留在当前语言")
	void linksStayInCurrentLanguage(String path, String expectedLink) throws Exception {
		mockMvc.perform(get(path))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("href=\"" + expectedLink + "\"")));
	}

	@Test
	@DisplayName("只写 /ja 时，跳到日文首页 /ja/")
	void redirectsToLanguageHome() throws Exception {
		mockMvc.perform(get("/ja"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/ja/"));
	}

	@Test
	@DisplayName("碰巧以 ja 开头的网址，不当作日文")
	void similarPathIsNotLanguage() throws Exception {
		mockMvc.perform(get("/japan"))
			.andExpect(status().isNotFound());
	}

	@ParameterizedTest
	@CsvSource({ "/ja/admin, /ja/admin/login", "/en/admin/posts, /en/admin/login" })
	@DisplayName("加上语言前缀，也不能绕过后台的登录")
	void languagePrefixDoesNotBypassLogin(String path, String loginPage) throws Exception {
		mockMvc.perform(get(path))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl(loginPage));
	}

	@ParameterizedTest
	@CsvSource({ "/about, 关于", "/ja/about, 自己紹介", "/en/about, About" })
	@DisplayName("页面上的文字按网址换成对应的语言")
	void showsTextInCurrentLanguage(String path, String title) throws Exception {
		mockMvc.perform(get(path))
			.andExpect(content().string(containsString(title + "</h1>")));
	}

	@ParameterizedTest
	@CsvSource({ "/posts/hello, zh-CN", "/ja/posts/hello, ja", "/en/posts/hello, en" })
	@DisplayName("切换按钮指向同一个页面的另外两种语言")
	void switcherLinksToSamePageInOtherLanguages(String path, String language) throws Exception {
		mockMvc.perform(get(path))
			.andExpect(content().string(containsString("<html lang=\"" + language + "\"")))
			.andExpect(content().string(containsString("href=\"/posts/hello\"")))
			.andExpect(content().string(containsString("href=\"/ja/posts/hello\"")))
			.andExpect(content().string(containsString("href=\"/en/posts/hello\"")));
	}

}
