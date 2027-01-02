package com.jince.site.controller;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.jince.site.config.AppProperties;
import com.jince.site.dto.LocalizedText;
import com.jince.site.dto.PostView;
import com.jince.site.dto.ProfileView;
import com.jince.site.service.MarkdownService;
import com.jince.site.service.PostService;
import com.jince.site.service.ProfileService;
import com.jince.site.support.DateFormatter;
import com.jince.site.support.SiteLanguage;

import lombok.RequiredArgsConstructor;

/**
 * 文章的订阅源（Atom 格式）。读者可以用 RSS 阅读器订阅 /feed.xml（日文），
 * 中文版是 /zh/feed.xml，英文版是 /en/feed.xml。
 */
@Controller
@RequiredArgsConstructor
public class FeedController {

	private static final int ENTRY_COUNT = 20;

	private final PostService postService;

	private final ProfileService profileService;

	private final MarkdownService markdownService;

	private final DateFormatter dates;

	private final AppProperties properties;

	@GetMapping(value = "/feed.xml", produces = "application/atom+xml;charset=UTF-8")
	@ResponseBody
	public String feed(Locale locale) {
		SiteLanguage language = SiteLanguage.of(locale);
		ProfileView profile = profileService.get(language);
		List<PostView> posts = postService.findLatestPublished(ENTRY_COUNT, language);
		String homeUrl = properties.site().baseUrl() + language.getPrefix();
		OffsetDateTime updated = posts.isEmpty() ? OffsetDateTime.now() : posts.getFirst().updatedAt();

		StringBuilder xml = new StringBuilder();
		xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		xml.append("<feed xmlns=\"http://www.w3.org/2005/Atom\" xml:lang=\"")
			.append(language.getLocale().toLanguageTag())
			.append("\">\n");
		xml.append("  ").append(element("title", "", profile.name()));
		xml.append("  <id>").append(escape(homeUrl)).append("/</id>\n");
		xml.append("  <link href=\"").append(escape(homeUrl)).append("/\"/>\n");
		xml.append("  <link rel=\"self\" href=\"").append(escape(homeUrl)).append("/feed.xml\"/>\n");
		xml.append("  <updated>").append(dates.iso(updated)).append("</updated>\n");
		xml.append("  <author><name>").append(escape(profile.name().text())).append("</name></author>\n");
		for (PostView post : posts) {
			String url = homeUrl + "/posts/" + post.slug();
			xml.append("  <entry>\n");
			xml.append("    ").append(element("title", "", post.title()));
			xml.append("    <id>").append(escape(url)).append("</id>\n");
			xml.append("    <link href=\"").append(escape(url)).append("\"/>\n");
			xml.append("    <published>").append(dates.iso(post.publishedAt())).append("</published>\n");
			xml.append("    <updated>").append(dates.iso(post.updatedAt())).append("</updated>\n");
			if (post.summary().text() != null) {
				xml.append("    ").append(element("summary", "", post.summary()));
			}
			xml.append("    ").append(element("content", " type=\"html\"", post.body().map(markdownService::toHtml)));
			xml.append("  </entry>\n");
		}
		xml.append("</feed>\n");
		return xml.toString();
	}

	/**
	 * 一行文字内容。没有翻译、显示中文原文时，加上 xml:lang 标明是中文。
	 */
	private static String element(String name, String attributes, LocalizedText content) {
		String lang = content.lang() == null ? "" : " xml:lang=\"" + content.lang() + "\"";
		return "<" + name + attributes + lang + ">" + escape(content.text()) + "</" + name + ">\n";
	}

	/**
	 * 把 XML 里有特殊含义的字符换成安全的写法。
	 */
	private static String escape(String text) {
		return text
			.replace("&", "&amp;")
			.replace("<", "&lt;")
			.replace(">", "&gt;")
			.replace("\"", "&quot;")
			.replace("'", "&apos;");
	}

}
