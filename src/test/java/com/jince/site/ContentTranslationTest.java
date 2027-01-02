package com.jince.site;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * 正文翻译的测试：/ja、/en 显示对应的翻译，没有翻译时显示中文。
 * 每个测试结束后，写进数据库的翻译会自动撤销。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class ContentTranslationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	@DisplayName("文章：日文页显示日文，没有英文翻译的英文页显示中文")
	void postIsShownInCurrentLanguage() throws Exception {
		translatePost("サイトを公開しました", "最初の記事です。", "今日から**公開**します。");

		assertThat(open("/ja/posts/hello"))
			.contains("<h1 class=\"article__title\">サイトを公開しました</h1>")
			.contains("<title>サイトを公開しました · ")
			.contains("<meta name=\"description\" content=\"最初の記事です。\">")
			.contains("<div class=\"prose\"><p>今日から<strong>公開</strong>します。</p>")
			.doesNotContain("网站开张了");
		assertThat(open("/en/posts/hello"))
			.contains("<h1 class=\"article__title\" lang=\"zh-CN\">网站开张了</h1>")
			.contains("<div class=\"prose\" lang=\"zh-CN\"><p>这个网站从今天开始运行。</p>");
		assertThat(open("/ja/posts")).contains("<span class=\"row__title\">サイトを公開しました</span>");
		assertThat(open("/en/posts")).contains("<span class=\"row__title\" lang=\"zh-CN\">网站开张了</span>");
		assertThat(open("/ja/")).contains("<span class=\"row__title\">サイトを公開しました</span>");
	}

	@Test
	@DisplayName("只翻译了标题时，正文仍然显示中文，并且只有正文带中文标记")
	void untranslatedPartFallsBackToChinese() throws Exception {
		translatePost("サイトを公開しました", null, null);

		assertThat(open("/ja/posts/hello"))
			.contains("<h1 class=\"article__title\">サイトを公開しました</h1>")
			.contains("<div class=\"prose\" lang=\"zh-CN\"><p>这个网站从今天开始运行。</p>");
	}

	@ParameterizedTest
	@ValueSource(strings = { "/", "/posts", "/posts/hello", "/works", "/works/this-site", "/now", "/journey" })
	@DisplayName("中文页仍然显示中文，正文不另外加语言标记")
	void chinesePagesStayTheSame(String path) throws Exception {
		translatePost("サイトを公開しました", "最初の記事です。", "本文");

		String main = open(path).replaceAll("(?s)^.*<main|</main>.*$", "");

		assertThat(main).doesNotContain("サイトを公開しました").doesNotContain("lang=");
	}

	@Test
	@DisplayName("个人信息：名字、自我介绍、关于都跟随语言")
	void profileIsShownInCurrentLanguage() throws Exception {
		jdbc.update("""
				INSERT INTO profile_translations (profile_id, language, name, intro, about_md)
				VALUES (1, 'ja', '曾進', 'Java を勉強しています。', '**自己紹介**の本文')
				""");

		assertThat(open("/ja/"))
			.contains("はじめまして、曾進です。")
			.contains("<p class=\"intro__text\">Java を勉強しています。</p>")
			.contains("<meta name=\"description\" content=\"Java を勉強しています。\">")
			.contains("<meta property=\"og:description\" content=\"Java を勉強しています。\">")
			.contains("<title>曾進</title>");
		assertThat(open("/ja/about")).contains("<div class=\"prose\"><p><strong>自己紹介</strong>の本文</p>");
		assertThat(open("/en/"))
			.contains("Hi, I'm <span lang=\"zh-CN\">曾进</span>.")
			.contains("<p class=\"intro__text\" lang=\"zh-CN\">正在学 Java");
		assertThat(open("/en/about")).contains("<div class=\"prose\" lang=\"zh-CN\"><p>这里还没有写。</p>");
	}

	@Test
	@DisplayName("作品：列表、详情和首页都跟随语言")
	void workIsShownInCurrentLanguage() throws Exception {
		jdbc.update("""
				INSERT INTO work_translations (work_id, language, title, summary, body_md)
				SELECT id, 'en', 'This website', 'A personal website.', 'Built with Java.'
				FROM works WHERE slug = 'this-site'
				""");

		for (String path : new String[] { "/en/", "/en/works" }) {
			assertThat(open(path))
				.contains("<span class=\"card__title\">This website</span>")
				.contains("<span class=\"card__text\">A personal website.</span>");
		}
		assertThat(open("/en/works/this-site"))
			.contains("<h1 class=\"article__title\">This website</h1>")
			.contains("<p class=\"article__lead\">A personal website.</p>")
			.contains("<meta name=\"description\" content=\"A personal website.\">")
			.contains("<p>Built with Java.</p>");
		assertThat(open("/ja/works"))
			.contains("<span class=\"card__title\" lang=\"zh-CN\">这个网站</span>")
			.contains("<span class=\"card__text\" lang=\"zh-CN\">用 Spring Boot");
	}

	@Test
	@DisplayName("近况：首页、最新一条和以前的存档都跟随语言")
	void nowIsShownInCurrentLanguage() throws Exception {
		jdbc.update("INSERT INTO now_entries (body_md, created_at) VALUES ('以前的近况内容', now() - interval '90 days')");
		jdbc.update("""
				INSERT INTO now_entry_translations (now_entry_id, language, body_md)
				SELECT id, 'ja', '- 勉強中：Java' FROM now_entries ORDER BY created_at DESC LIMIT 1
				""");

		assertThat(open("/ja/")).contains("<div class=\"prose prose--compact\"><ul>\n<li>勉強中：Java</li>");
		assertThat(open("/ja/now"))
			.contains("<div class=\"prose\"><ul>\n<li>勉強中：Java</li>")
			.contains("<div class=\"row__body prose prose--compact\" lang=\"zh-CN\"><p>以前的近况内容</p>");
	}

	@Test
	@DisplayName("历程：标题和补充说明都跟随语言")
	void journeyIsShownInCurrentLanguage() throws Exception {
		jdbc.update("UPDATE journey_entries SET description = '补充说明的内容'");
		jdbc.update("""
				INSERT INTO journey_entry_translations (journey_entry_id, language, title)
				SELECT id, 'ja', 'このサイトを作り始めた' FROM journey_entries
				""");

		assertThat(open("/ja/")).contains("<span class=\"row__title\">このサイトを作り始めた</span>");
		assertThat(open("/ja/journey"))
			.contains("<span class=\"row__title\">このサイトを作り始めた</span>")
			.contains("<span class=\"row__note\" lang=\"zh-CN\">补充说明的内容</span>");
	}

	@Test
	@DisplayName("喜欢的东西：同一类别只在一项里填了翻译，其他项也会用上")
	void likeCategoryTranslationIsShared() throws Exception {
		jdbc.update("""
				INSERT INTO like_items (category, title, note)
				VALUES ('书', '第一本书', '第一条感想'), ('书', '第二本书', '第二条感想')
				""");
		jdbc.update("""
				INSERT INTO like_item_translations (like_item_id, language, category, title, note)
				SELECT id, 'ja', '本', '一冊目の本', '一つ目の感想' FROM like_items WHERE title = '第一本书'
				""");

		String likes = open("/ja/likes");
		assertThat(likes)
			.containsOnlyOnce("<h2 class=\"label\">本</h2>")
			.contains("<span class=\"row__title\">一冊目の本</span>")
			.contains("<span class=\"row__note\">一つ目の感想</span>")
			.contains("<span class=\"row__title\" lang=\"zh-CN\">第二本书</span>")
			.contains("<span class=\"row__note\" lang=\"zh-CN\">第二条感想</span>")
			.doesNotContain(">书<");
		assertThat(open("/ja/")).contains("<span class=\"row__meta\">本</span>").doesNotContain(">书<");
		assertThat(open("/en/likes")).containsOnlyOnce("<h2 class=\"label\" lang=\"zh-CN\">书</h2>");
	}

	@Test
	@DisplayName("订阅源：文字和链接跟随语言，没有翻译的部分标明是中文")
	void feedFollowsLanguage() throws Exception {
		translatePost("サイトを公開しました", null, "今日から公開します。");

		assertThat(open("/ja/feed.xml"))
			.contains("xml:lang=\"ja\"")
			.contains("<title>サイトを公開しました</title>")
			.contains("<link href=\"http://localhost:8080/ja/posts/hello\"/>")
			.contains("<link rel=\"self\" href=\"http://localhost:8080/ja/feed.xml\"/>")
			.contains("<summary xml:lang=\"zh-CN\">这个网站的第一篇文章。</summary>")
			.contains("今日から公開します。");
		assertThat(open("/feed.xml"))
			.contains("<title>网站开张了</title>")
			.contains("<link href=\"http://localhost:8080/posts/hello\"/>");
	}

	@ParameterizedTest
	@CsvSource({ "/, /", "/ja/, /", "/en/about, /about", "/posts/hello, /posts/hello", "/ja/works, /works" })
	@DisplayName("每个页面都告诉搜索引擎三种语言版本的地址")
	void pageLinksToOtherLanguagesForSearchEngines(String path, String pagePath) throws Exception {
		assertThat(open(path))
			.contains("<link rel=\"alternate\" hreflang=\"zh\" href=\"http://localhost:8080" + pagePath + "\">")
			.contains("<link rel=\"alternate\" hreflang=\"ja\" href=\"http://localhost:8080/ja" + pagePath + "\">")
			.contains("<link rel=\"alternate\" hreflang=\"en\" href=\"http://localhost:8080/en" + pagePath + "\">")
			.contains("<link rel=\"alternate\" hreflang=\"x-default\" href=\"http://localhost:8080/en" + pagePath + "\">");
	}

	@Test
	@DisplayName("翻译里写的 HTML 标签不会生效")
	void translatedNameIsEscaped() throws Exception {
		jdbc.update("UPDATE profile SET name = '<b>名字</b>'");

		assertThat(open("/en/")).contains("&lt;b&gt;名字&lt;/b&gt;").doesNotContain("<b>名字</b>");
	}

	private void translatePost(String title, String summary, String bodyMd) {
		jdbc.update("""
				INSERT INTO post_translations (post_id, language, title, summary, body_md)
				SELECT id, 'ja', ?, ?, ? FROM posts WHERE slug = 'hello'
				""", title, summary, bodyMd);
	}

	private String open(String path) throws Exception {
		return mockMvc.perform(get(path))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString(StandardCharsets.UTF_8);
	}

}
