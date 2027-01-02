package com.jince.site.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jince.site.dto.LikeView;
import com.jince.site.entity.LikeItem;
import com.jince.site.entity.LikeItemTranslation;
import com.jince.site.exception.NotFoundException;
import com.jince.site.form.LikeItemForm;
import com.jince.site.mapper.LikeItemMapper;
import com.jince.site.support.SiteLanguage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 「喜欢的东西」的业务逻辑。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LikeService {

	private final LikeItemMapper likeItemMapper;

	public List<LikeItem> findAll() {
		return likeItemMapper.findAll();
	}

	public List<LikeView> findRecent(int limit, SiteLanguage language) {
		return likeItemMapper.findRecent(limit, language).stream()
			.map(item -> LikeView.of(item, language))
			.toList();
	}

	/**
	 * 全部按中文类别分组。组名用第一项的类别，翻译由 SQL 保证同一类别的每一项都一样有。
	 */
	public List<List<LikeView>> findAllGroupedByCategory(SiteLanguage language) {
		Map<String, List<LikeView>> groups = new LinkedHashMap<>();
		for (LikeItem item : likeItemMapper.findAllWithTranslation(language)) {
			groups.computeIfAbsent(item.getCategory(), category -> new ArrayList<>()).add(LikeView.of(item, language));
		}
		return List.copyOf(groups.values());
	}

	/** 编辑用的表单，包括已经填好的翻译 */
	public LikeItemForm getForm(Long id) {
		return toForm(getById(id));
	}

	private LikeItem getById(Long id) {
		LikeItem item = likeItemMapper.findById(id);
		if (item == null) {
			throw new NotFoundException("没有这一项：id=" + id);
		}
		return item;
	}

	@Transactional
	public LikeItem create(LikeItemForm form) {
		LikeItem item = new LikeItem();
		form.applyTo(item);
		likeItemMapper.insert(item);
		saveTranslations(item.getId(), form);
		log.info("喜欢的东西已新建：id={}", item.getId());
		return item;
	}

	@Transactional
	public void update(Long id, LikeItemForm form) {
		LikeItem item = getById(id);
		form.applyTo(item);
		likeItemMapper.update(item);
		saveTranslations(id, form);
		log.info("喜欢的东西已更新：id={}", id);
	}

	@Transactional
	public void delete(Long id) {
		likeItemMapper.delete(id);
		log.info("喜欢的东西已删除：id={}", id);
	}

	/** 中文内容加上已经填好的翻译 */
	private LikeItemForm toForm(LikeItem item) {
		LikeItemForm form = LikeItemForm.from(item);
		for (SiteLanguage language : SiteLanguage.translated()) {
			LikeItemTranslation translation = likeItemMapper.findTranslation(item.getId(), language);
			if (translation != null) {
				form.getTranslations().put(language, LikeItemForm.Translation.from(translation));
			}
		}
		return form;
	}

	/**
	 * 保存翻译：先全部删除，再把填了内容的语言重新写进去。
	 */
	private void saveTranslations(Long id, LikeItemForm form) {
		likeItemMapper.deleteTranslations(id);
		for (SiteLanguage language : SiteLanguage.translated()) {
			LikeItemForm.Translation translation = form.getTranslations().get(language);
			if (!translation.isEmpty()) {
				likeItemMapper.insertTranslation(id, language, translation.toEntity());
			}
		}
	}

}
