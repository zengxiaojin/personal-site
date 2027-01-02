package com.jince.site.controller;

import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.jince.site.dto.WorkView;
import com.jince.site.service.MarkdownService;
import com.jince.site.service.WorkService;
import com.jince.site.support.SiteLanguage;

import lombok.RequiredArgsConstructor;

/**
 * 作品的列表页和详情页。
 */
@Controller
@RequiredArgsConstructor
public class WorkController {

	private final WorkService workService;

	private final MarkdownService markdownService;

	@GetMapping("/works")
	public String list(Model model, Locale locale) {
		model.addAttribute("works", workService.findAll(SiteLanguage.of(locale)));
		return "works/list";
	}

	@GetMapping("/works/{slug}")
	public String detail(@PathVariable String slug, Model model, Locale locale) {
		WorkView work = workService.getBySlug(slug, SiteLanguage.of(locale));
		model.addAttribute("work", work);
		model.addAttribute("body", work.body().map(markdownService::toHtml));
		return "works/detail";
	}

}
