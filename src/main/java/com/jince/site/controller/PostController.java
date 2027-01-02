package com.jince.site.controller;

import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.jince.site.dto.PostView;
import com.jince.site.service.MarkdownService;
import com.jince.site.service.PostService;
import com.jince.site.support.SiteLanguage;

import lombok.RequiredArgsConstructor;

/**
 * 文章的列表页和正文页。
 */
@Controller
@RequiredArgsConstructor
public class PostController {

	private final PostService postService;

	private final MarkdownService markdownService;

	@GetMapping("/posts")
	public String list(Model model, Locale locale) {
		model.addAttribute("postsByYear", postService.findPublishedGroupedByYear(SiteLanguage.of(locale)));
		return "posts/list";
	}

	@GetMapping("/posts/{slug}")
	public String detail(@PathVariable String slug, Model model, Locale locale) {
		PostView post = postService.getPublishedBySlug(slug, SiteLanguage.of(locale));
		model.addAttribute("post", post);
		model.addAttribute("body", post.body().map(markdownService::toHtml));
		return "posts/detail";
	}

}
