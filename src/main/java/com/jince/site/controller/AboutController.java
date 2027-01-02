package com.jince.site.controller;

import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.jince.site.dto.LocalizedText;
import com.jince.site.service.MarkdownService;
import com.jince.site.service.ProfileService;
import com.jince.site.support.SiteLanguage;

import lombok.RequiredArgsConstructor;

/**
 * 「关于」页。
 */
@Controller
@RequiredArgsConstructor
public class AboutController {

	private final ProfileService profileService;

	private final MarkdownService markdownService;

	@GetMapping("/about")
	public String about(Model model, Locale locale) {
		LocalizedText about = profileService.get(SiteLanguage.of(locale)).about();
		model.addAttribute("about", about.map(markdownService::toHtml));
		return "about";
	}

}
