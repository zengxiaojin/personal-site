package com.jince.site.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jince.site.dto.JourneyView;
import com.jince.site.entity.JourneyEntry;
import com.jince.site.entity.JourneyEntryTranslation;
import com.jince.site.exception.NotFoundException;
import com.jince.site.form.JourneyEntryForm;
import com.jince.site.mapper.JourneyEntryMapper;
import com.jince.site.support.SiteLanguage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 历程的业务逻辑。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class JourneyService {

	private final JourneyEntryMapper journeyEntryMapper;

	public List<JourneyEntry> findAll() {
		return journeyEntryMapper.findAll();
	}

	public List<JourneyView> findRecent(int limit, SiteLanguage language) {
		return journeyEntryMapper.findRecent(limit, language).stream()
			.map(entry -> JourneyView.of(entry, language))
			.toList();
	}

	/**
	 * 全部历程按年份分组，新的年份在前。
	 */
	public Map<Integer, List<JourneyView>> findAllGroupedByYear(SiteLanguage language) {
		Map<Integer, List<JourneyView>> groups = new LinkedHashMap<>();
		for (JourneyEntry entry : journeyEntryMapper.findAllWithTranslation(language)) {
			groups.computeIfAbsent(entry.getYear(), year -> new ArrayList<>())
				.add(JourneyView.of(entry, language));
		}
		return groups;
	}

	/** 编辑用的表单，包括已经填好的翻译 */
	public JourneyEntryForm getForm(Long id) {
		return toForm(getById(id));
	}

	private JourneyEntry getById(Long id) {
		JourneyEntry entry = journeyEntryMapper.findById(id);
		if (entry == null) {
			throw new NotFoundException("没有这条历程：id=" + id);
		}
		return entry;
	}

	@Transactional
	public JourneyEntry create(JourneyEntryForm form) {
		JourneyEntry entry = new JourneyEntry();
		form.applyTo(entry);
		journeyEntryMapper.insert(entry);
		saveTranslations(entry.getId(), form);
		log.info("历程已新建：id={}", entry.getId());
		return entry;
	}

	@Transactional
	public void update(Long id, JourneyEntryForm form) {
		JourneyEntry entry = getById(id);
		form.applyTo(entry);
		journeyEntryMapper.update(entry);
		saveTranslations(id, form);
		log.info("历程已更新：id={}", id);
	}

	@Transactional
	public void delete(Long id) {
		journeyEntryMapper.delete(id);
		log.info("历程已删除：id={}", id);
	}

	/** 中文内容加上已经填好的翻译 */
	private JourneyEntryForm toForm(JourneyEntry entry) {
		JourneyEntryForm form = JourneyEntryForm.from(entry);
		for (SiteLanguage language : SiteLanguage.translated()) {
			JourneyEntryTranslation translation = journeyEntryMapper.findTranslation(entry.getId(), language);
			if (translation != null) {
				form.getTranslations().put(language, JourneyEntryForm.Translation.from(translation));
			}
		}
		return form;
	}

	/**
	 * 保存翻译：先全部删除，再把填了内容的语言重新写进去。
	 */
	private void saveTranslations(Long id, JourneyEntryForm form) {
		journeyEntryMapper.deleteTranslations(id);
		for (SiteLanguage language : SiteLanguage.translated()) {
			JourneyEntryForm.Translation translation = form.getTranslations().get(language);
			if (!translation.isEmpty()) {
				journeyEntryMapper.insertTranslation(id, language, translation.toEntity());
			}
		}
	}

}
