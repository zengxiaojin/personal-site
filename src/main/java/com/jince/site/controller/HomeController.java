package com.jince.site.controller;

import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.jince.site.service.JourneyService;
import com.jince.site.service.LikeService;
import com.jince.site.service.NowService;
import com.jince.site.service.PostService;
import com.jince.site.service.WorkService;
import com.jince.site.support.SiteLanguage;

import lombok.RequiredArgsConstructor;

/**
 * 首页。
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

	private static final int POST_COUNT = 5;

	private static final int WORK_COUNT = 4;

	private static final int JOURNEY_COUNT = 4;

	private static final int LIKE_COUNT = 6;

	private final NowService nowService;

	private final PostService postService;

	private final WorkService workService;

	private final JourneyService journeyService;

	private final LikeService likeService;

	@GetMapping("/")
	public String index(Model model, Locale locale) {
		SiteLanguage language = SiteLanguage.of(locale);
		nowService.findLatest(language).ifPresent(now -> model.addAttribute("now", now));
		model.addAttribute("posts", postService.findLatestPublished(POST_COUNT, language));
		model.addAttribute("works", workService.findTop(WORK_COUNT, language));
		model.addAttribute("journey", journeyService.findRecent(JOURNEY_COUNT, language));
		model.addAttribute("likes", likeService.findRecent(LIKE_COUNT, language));
		return "index";
	}

}
