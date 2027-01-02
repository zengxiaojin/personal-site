package com.jince.site.service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jince.site.dto.PostView;
import com.jince.site.entity.Post;
import com.jince.site.entity.PostStatus;
import com.jince.site.entity.PostTranslation;
import com.jince.site.exception.NotFoundException;
import com.jince.site.form.PostForm;
import com.jince.site.mapper.PostMapper;
import com.jince.site.support.DateFormatter;
import com.jince.site.support.SiteLanguage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 文章的业务逻辑。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {

	private final PostMapper postMapper;

	private final DateFormatter dates;

	public List<PostView> findLatestPublished(int limit, SiteLanguage language) {
		return postMapper.findLatestPublished(limit, language).stream()
			.map(post -> PostView.of(post, language))
			.toList();
	}

	/**
	 * 已发布的文章按发布年份分组，新的年份在前。
	 */
	public Map<Integer, List<PostView>> findPublishedGroupedByYear(SiteLanguage language) {
		Map<Integer, List<PostView>> groups = new LinkedHashMap<>();
		for (Post post : postMapper.findPublished(language)) {
			groups.computeIfAbsent(dates.year(post.getPublishedAt()), year -> new ArrayList<>())
				.add(PostView.of(post, language));
		}
		return groups;
	}

	public PostView getPublishedBySlug(String slug, SiteLanguage language) {
		Post post = postMapper.findPublishedBySlug(slug, language);
		if (post == null) {
			throw new NotFoundException("没有这篇文章：" + slug);
		}
		return PostView.of(post, language);
	}

	public List<Post> findAll() {
		return postMapper.findAll();
	}

	/** 编辑用的表单，包括已经填好的翻译 */
	public PostForm getForm(Long id) {
		return toForm(getById(id));
	}

	private Post getById(Long id) {
		Post post = postMapper.findById(id);
		if (post == null) {
			throw new NotFoundException("没有这篇文章：id=" + id);
		}
		return post;
	}

	/**
	 * 这个网址名是否已经被别的文章使用。
	 *
	 * @param excludeId 正在编辑的文章的 id（新建时为 null）
	 */
	public boolean isSlugTaken(String slug, Long excludeId) {
		return postMapper.countBySlug(slug, excludeId) > 0;
	}

	@Transactional
	public Post create(PostForm form) {
		Post post = new Post();
		form.applyTo(post);
		setPublishedAtIfNeeded(post);
		postMapper.insert(post);
		saveTranslations(post.getId(), form);
		log.info("文章已新建：id={}, slug={}", post.getId(), post.getSlug());
		return post;
	}

	@Transactional
	public void update(Long id, PostForm form) {
		Post post = getById(id);
		form.applyTo(post);
		setPublishedAtIfNeeded(post);
		postMapper.update(post);
		saveTranslations(id, form);
		log.info("文章已更新：id={}, slug={}", id, post.getSlug());
	}

	@Transactional
	public void delete(Long id) {
		postMapper.delete(id);
		log.info("文章已删除：id={}", id);
	}

	/**
	 * 第一次发布时记下发布时间。之后再编辑，发布时间保持不变。
	 */
	private void setPublishedAtIfNeeded(Post post) {
		if (post.getStatus() == PostStatus.PUBLISHED && post.getPublishedAt() == null) {
			post.setPublishedAt(OffsetDateTime.now());
		}
	}

	/** 中文内容加上已经填好的翻译 */
	private PostForm toForm(Post post) {
		PostForm form = PostForm.from(post);
		for (SiteLanguage language : SiteLanguage.translated()) {
			PostTranslation translation = postMapper.findTranslation(post.getId(), language);
			if (translation != null) {
				form.getTranslations().put(language, PostForm.Translation.from(translation));
			}
		}
		return form;
	}

	/**
	 * 保存翻译：先全部删除，再把填了内容的语言重新写进去。
	 */
	private void saveTranslations(Long id, PostForm form) {
		postMapper.deleteTranslations(id);
		for (SiteLanguage language : SiteLanguage.translated()) {
			PostForm.Translation translation = form.getTranslations().get(language);
			if (!translation.isEmpty()) {
				postMapper.insertTranslation(id, language, translation.toEntity());
			}
		}
	}

}
