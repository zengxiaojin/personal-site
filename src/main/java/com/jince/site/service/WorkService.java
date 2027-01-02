package com.jince.site.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jince.site.dto.WorkView;
import com.jince.site.entity.Work;
import com.jince.site.entity.WorkTranslation;
import com.jince.site.exception.NotFoundException;
import com.jince.site.form.WorkForm;
import com.jince.site.mapper.WorkMapper;
import com.jince.site.support.SiteLanguage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 作品的业务逻辑。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WorkService {

	private final WorkMapper workMapper;

	/** 公开页面用的全部作品 */
	public List<WorkView> findAll(SiteLanguage language) {
		return toViews(workMapper.findAllWithTranslation(language), language);
	}

	public List<WorkView> findTop(int limit, SiteLanguage language) {
		return toViews(workMapper.findTop(limit, language), language);
	}

	public WorkView getBySlug(String slug, SiteLanguage language) {
		Work work = workMapper.findBySlug(slug, language);
		if (work == null) {
			throw new NotFoundException("没有这个作品：" + slug);
		}
		return WorkView.of(work, language);
	}

	/** 管理后台用的全部作品 */
	public List<Work> findAll() {
		return workMapper.findAll();
	}

	/** 编辑用的表单，包括已经填好的翻译 */
	public WorkForm getForm(Long id) {
		return toForm(getById(id));
	}

	private Work getById(Long id) {
		Work work = workMapper.findById(id);
		if (work == null) {
			throw new NotFoundException("没有这个作品：id=" + id);
		}
		return work;
	}

	/**
	 * 这个网址名是否已经被别的作品使用。
	 *
	 * @param excludeId 正在编辑的作品的 id（新建时为 null）
	 */
	public boolean isSlugTaken(String slug, Long excludeId) {
		return workMapper.countBySlug(slug, excludeId) > 0;
	}

	@Transactional
	public Work create(WorkForm form) {
		Work work = new Work();
		form.applyTo(work);
		workMapper.insert(work);
		saveTranslations(work.getId(), form);
		log.info("作品已新建：id={}, slug={}", work.getId(), work.getSlug());
		return work;
	}

	@Transactional
	public void update(Long id, WorkForm form) {
		Work work = getById(id);
		form.applyTo(work);
		workMapper.update(work);
		saveTranslations(id, form);
		log.info("作品已更新：id={}, slug={}", id, work.getSlug());
	}

	@Transactional
	public void delete(Long id) {
		workMapper.delete(id);
		log.info("作品已删除：id={}", id);
	}

	private static List<WorkView> toViews(List<Work> works, SiteLanguage language) {
		return works.stream().map(work -> WorkView.of(work, language)).toList();
	}

	/** 中文内容加上已经填好的翻译 */
	private WorkForm toForm(Work work) {
		WorkForm form = WorkForm.from(work);
		for (SiteLanguage language : SiteLanguage.translated()) {
			WorkTranslation translation = workMapper.findTranslation(work.getId(), language);
			if (translation != null) {
				form.getTranslations().put(language, WorkForm.Translation.from(translation));
			}
		}
		return form;
	}

	/**
	 * 保存翻译：先全部删除，再把填了内容的语言重新写进去。
	 */
	private void saveTranslations(Long id, WorkForm form) {
		workMapper.deleteTranslations(id);
		for (SiteLanguage language : SiteLanguage.translated()) {
			WorkForm.Translation translation = form.getTranslations().get(language);
			if (!translation.isEmpty()) {
				workMapper.insertTranslation(id, language, translation.toEntity());
			}
		}
	}

}
