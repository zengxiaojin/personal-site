package com.jince.site.controller;

import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.jince.site.service.LikeService;
import com.jince.site.support.SiteLanguage;

import lombok.RequiredArgsConstructor;

/**
 * 「喜欢」页：喜欢的东西。
 */
@Controller
@RequiredArgsConstructor
public class LikeController {

	private final LikeService likeService;

	@GetMapping("/likes")
	public String likes(Model model, Locale locale) {
		model.addAttribute("likeGroups", likeService.findAllGroupedByCategory(SiteLanguage.of(locale)));
		return "likes";
	}

}
