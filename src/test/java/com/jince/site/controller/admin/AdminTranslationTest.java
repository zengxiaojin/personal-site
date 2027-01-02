package com.jince.site.controller.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.jince.site.TestcontainersConfiguration;

/**
 * 在管理后台填写日文、英文翻译的测试：从提交表单到数据库，再到公开页面。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
@WithMockUser(roles = "ADMIN")
class AdminTranslationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	@DisplayName("新建文章时可以一起保存日文和英文")
	void createsPostWithTranslations() throws Exception {
		submit("/admin/posts", "slug", "new-post", "title", "中文标题", "bodyMd", "中文正文", "status", "PUBLISHED",
				"translations[JA].title", "日本語の題名", "translations[JA].summary", "日本語の概要",
				"translations[JA].bodyMd", "日本語の本文",
				"translations[EN].title", "English title")
			.andExpect(redirectedUrl("/admin/posts"));

		assertThat(open("/zh/posts/new-post")).contains("中文标题").contains("中文正文");
		assertThat(open("/posts/new-post")).contains("日本語の題名").contains("日本語の概要").contains("日本語の本文");
		assertThat(open("/en/posts/new-post")).contains("English title").contains("中文正文");
	}

	@Test
	@DisplayName("编辑文章时，能看到并修改已有的翻译；清空后恢复显示中文")
	void editsAndClearsPostTranslation() throws Exception {
		long id = idOf("posts");
		submit("/admin/posts/" + id, "slug", "hello", "title", "网站开张了", "bodyMd", "正文", "status", "PUBLISHED",
				"translations[JA].title", "修正前")
			.andExpect(redirectedUrl("/admin/posts"));
		assertThat(open("/admin/posts/" + id + "/edit")).contains("value=\"修正前\"");

		submit("/admin/posts/" + id, "slug", "hello", "title", "网站开张了", "bodyMd", "正文", "status", "PUBLISHED",
				"translations[JA].title", "修正後");
		assertThat(open("/posts/hello")).contains("修正後").doesNotContain("修正前");

		submit("/admin/posts/" + id, "slug", "hello", "title", "网站开张了", "bodyMd", "正文", "status", "PUBLISHED",
				"translations[JA].title", "  ");
		assertThat(open("/posts/hello")).contains("网站开张了");
		assertThat(count("post_translations")).isZero();
	}

	@Test
	@DisplayName("翻译太长时不保存，并在那一格下面显示提示")
	void showsErrorWhenTranslationIsTooLong() throws Exception {
		long id = idOf("posts");

		String page = submit("/admin/posts/" + id, "slug", "hello", "title", "网站开张了", "bodyMd", "正文",
				"status", "PUBLISHED", "translations[EN].title", "a".repeat(201))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrors("form", "translations[EN].title"))
			.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

		assertThat(page).contains("标题不能超过 200 个字").containsOnlyOnce("<details class=\"translation\" open=\"open\">");
		assertThat(count("post_translations")).isZero();
	}

	@Test
	@DisplayName("删除文章时，翻译也一起删除")
	void deletesTranslationsTogether() throws Exception {
		long id = idOf("posts");
		jdbc.update("INSERT INTO post_translations (post_id, language, title) VALUES (?, 'ja', '題名')", id);

		submit("/admin/posts/" + id + "/delete").andExpect(redirectedUrl("/admin/posts"));

		assertThat(count("post_translations")).isZero();
	}

	@Test
	@DisplayName("个人信息的翻译可以保存和修改，邮箱和 GitHub 不受影响")
	void savesProfileTranslation() throws Exception {
		submit("/admin/profile", "name", "曾进", "intro", "中文介绍", "aboutMd", "中文的关于", "email", "a@example.com",
				"translations[JA].name", "曾進", "translations[JA].intro", "日本語の紹介",
				"translations[JA].aboutMd", "日本語の自己紹介",
				"translations[EN].name", "Zeng Jin")
			.andExpect(redirectedUrl("/admin/profile"));

		assertThat(open("/admin/profile")).contains("value=\"曾進\"").contains(">日本語の紹介</textarea>")
			.contains(">日本語の自己紹介</textarea>").contains("value=\"Zeng Jin\"");
		assertThat(open("/about")).contains("日本語の自己紹介").contains("a@example.com");
		assertThat(open("/en/")).contains("Hi, I'm Zeng Jin.").contains("中文介绍");
		assertThat(open("/zh/")).contains("你好，我是曾进。").contains("中文介绍");
	}

	@Test
	@DisplayName("作品的翻译可以保存，编辑时能看到")
	void savesWorkTranslation() throws Exception {
		long id = idOf("works");
		submit("/admin/works/" + id, "slug", "this-site", "title", "这个网站", "summary", "说明", "year", "2026",
				"sortOrder", "0", "translations[JA].title", "このサイト", "translations[JA].summary", "日本語の説明",
				"translations[JA].bodyMd", "日本語の詳細")
			.andExpect(redirectedUrl("/admin/works"));

		assertThat(open("/admin/works/" + id + "/edit")).contains("value=\"このサイト\"")
			.contains(">日本語の説明</textarea>").contains(">日本語の詳細</textarea>");
		assertThat(open("/works/this-site")).contains("このサイト").contains("日本語の説明").contains("日本語の詳細");
	}

	@Test
	@DisplayName("近况的翻译可以保存；写新的近况时，会带出上一次的三种语言")
	void savesNowTranslation() throws Exception {
		submit("/admin/now", "bodyMd", "中文近况", "translations[JA].bodyMd", "日本語の近況",
				"translations[EN].bodyMd", "News in English")
			.andExpect(redirectedUrl("/admin/now"));

		assertThat(open("/admin/now/new")).contains(">中文近况</textarea>").contains(">日本語の近況</textarea>")
			.contains(">News in English</textarea>");
		assertThat(open("/now")).contains("日本語の近況");
		assertThat(open("/en/now")).contains("News in English");
	}

	@Test
	@DisplayName("历程的翻译可以保存，编辑时能看到")
	void savesJourneyTranslation() throws Exception {
		long id = idOf("journey_entries");
		submit("/admin/journey/" + id, "year", "2026", "month", "11", "title", "开始做这个网站",
				"translations[JA].title", "このサイトを作り始めた", "translations[JA].description", "補足の説明")
			.andExpect(redirectedUrl("/admin/journey"));

		assertThat(open("/admin/journey/" + id + "/edit")).contains("value=\"このサイトを作り始めた\"")
			.contains(">補足の説明</textarea>");
		assertThat(open("/journey")).contains("このサイトを作り始めた").contains("補足の説明");
	}

	@Test
	@DisplayName("喜欢的东西的翻译可以保存，编辑时能看到")
	void savesLikeTranslation() throws Exception {
		submit("/admin/likes", "category", "书", "title", "一本书", "note", "感想", "sortOrder", "0",
				"translations[JA].category", "本", "translations[JA].title", "ある本", "translations[JA].note", "日本語の感想")
			.andExpect(redirectedUrl("/admin/likes"));

		assertThat(open("/admin/likes/" + idOf("like_items") + "/edit")).contains("value=\"本\"")
			.contains("value=\"ある本\"").contains(">日本語の感想</textarea>");
		assertThat(open("/likes")).contains(">本</h2>").contains("ある本").contains("日本語の感想");
	}

	@Test
	@DisplayName("网站默认是日文，但后台的提示仍然是中文")
	void adminMessagesStayChinese() throws Exception {
		String page = submit("/admin/journey", "year", "abc", "title", "标题").andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString(StandardCharsets.UTF_8);

		assertThat(page).contains("请填写数字");
	}

	/** 提交表单。后面的参数按「名字, 值, 名字, 值」的顺序写 */
	private ResultActions submit(String path, String... namesAndValues) throws Exception {
		var request = post(path).with(csrf());
		for (int i = 0; i < namesAndValues.length; i += 2) {
			request.param(namesAndValues[i], namesAndValues[i + 1]);
		}
		return mockMvc.perform(request);
	}

	private String open(String path) throws Exception {
		return mockMvc.perform(get(path))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString(StandardCharsets.UTF_8);
	}

	/** 表里只有一行时，取它的 id */
	private long idOf(String table) {
		return jdbc.queryForObject("SELECT id FROM " + table, Long.class);
	}

	private int count(String table) {
		return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
	}

}
