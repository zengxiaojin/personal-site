package com.jince.site.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jince.site.dto.LocalizedText;
import com.jince.site.dto.NowView;
import com.jince.site.entity.NowEntry;
import com.jince.site.entity.NowEntryTranslation;
import com.jince.site.exception.NotFoundException;
import com.jince.site.form.NowEntryForm;
import com.jince.site.mapper.NowEntryMapper;
import com.jince.site.support.SiteLanguage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 近况的业务逻辑。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NowService {

	private final NowEntryMapper nowEntryMapper;

	private final MarkdownService markdownService;

	/** 首页用的最新一条 */
	public Optional<NowView> findLatest(SiteLanguage language) {
		return Optional.ofNullable(nowEntryMapper.findLatestWithTranslation(language))
			.map(entry -> toView(entry, language));
	}

	/** 公开页面用的全部近况，新的在前 */
	public List<NowView> findAll(SiteLanguage language) {
		return nowEntryMapper.findAllWithTranslation(language).stream()
			.map(entry -> toView(entry, language))
			.toList();
	}

	/** 管理后台用的全部近况 */
	public List<NowEntry> findAll() {
		return nowEntryMapper.findAll();
	}

	/**
	 * 新写近况时的表单：先把上一次的内容（包括翻译）带出来，在它的基础上修改。
	 */
	public NowEntryForm getNewForm() {
		NowEntry latest = nowEntryMapper.findLatest();
		return latest == null ? new NowEntryForm() : toForm(latest);
	}

	/** 编辑用的表单，包括已经填好的翻译 */
	public NowEntryForm getForm(Long id) {
		return toForm(getById(id));
	}

	@Transactional
	public NowEntry create(NowEntryForm form) {
		NowEntry entry = new NowEntry();
		form.applyTo(entry);
		nowEntryMapper.insert(entry);
		saveTranslations(entry.getId(), form);
		log.info("近况已新建：id={}", entry.getId());
		return entry;
	}

	@Transactional
	public void update(Long id, NowEntryForm form) {
		NowEntry entry = getById(id);
		form.applyTo(entry);
		nowEntryMapper.update(entry);
		saveTranslations(id, form);
		log.info("近况已更新：id={}", id);
	}

	@Transactional
	public void delete(Long id) {
		nowEntryMapper.delete(id);
		log.info("近况已删除：id={}", id);
	}

	private NowEntry getById(Long id) {
		NowEntry entry = nowEntryMapper.findById(id);
		if (entry == null) {
			throw new NotFoundException("没有这条近况：id=" + id);
		}
		return entry;
	}

	private NowView toView(NowEntry entry, SiteLanguage language) {
		NowEntryTranslation translation = entry.getTranslation();
		String translated = translation == null ? null : translation.getBodyMd();
		LocalizedText body = LocalizedText.of(language, translated, entry.getBodyMd());
		return new NowView(entry.getCreatedAt(), body.map(markdownService::toHtml));
	}

	/** 中文内容加上已经填好的翻译 */
	private NowEntryForm toForm(NowEntry entry) {
		NowEntryForm form = NowEntryForm.from(entry);
		for (SiteLanguage language : SiteLanguage.translated()) {
			NowEntryTranslation translation = nowEntryMapper.findTranslation(entry.getId(), language);
			if (translation != null) {
				form.getTranslations().put(language, NowEntryForm.Translation.from(translation));
			}
		}
		return form;
	}

	/**
	 * 保存翻译：先全部删除，再把填了内容的语言重新写进去。
	 */
	private void saveTranslations(Long id, NowEntryForm form) {
		nowEntryMapper.deleteTranslations(id);
		for (SiteLanguage language : SiteLanguage.translated()) {
			NowEntryForm.Translation translation = form.getTranslations().get(language);
			if (!translation.isEmpty()) {
				nowEntryMapper.insertTranslation(id, language, translation.toEntity());
			}
		}
	}

}
