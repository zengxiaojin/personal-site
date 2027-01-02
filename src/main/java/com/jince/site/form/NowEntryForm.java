package com.jince.site.form;

import java.util.Map;

import com.jince.site.entity.NowEntry;
import com.jince.site.entity.NowEntryTranslation;
import com.jince.site.support.SiteLanguage;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 管理后台里近况表单的输入内容。
 */
@Data
public class NowEntryForm {

	@NotBlank(message = "请填写内容")
	private String bodyMd;

	/** 日文和英文的翻译，都可以不填 */
	private Map<SiteLanguage, @Valid Translation> translations = SiteLanguage.blankTranslations(Translation::new);

	public static NowEntryForm from(NowEntry entry) {
		NowEntryForm form = new NowEntryForm();
		form.setBodyMd(entry.getBodyMd());
		return form;
	}

	public void applyTo(NowEntry entry) {
		entry.setBodyMd(bodyMd);
	}

	/**
	 * 近况的一种语言的翻译。留空的项目会显示中文。
	 */
	@Data
	public static class Translation {

		private String bodyMd;

		public static Translation from(NowEntryTranslation entity) {
			Translation translation = new Translation();
			translation.setBodyMd(entity.getBodyMd());
			return translation;
		}

		public NowEntryTranslation toEntity() {
			NowEntryTranslation entity = new NowEntryTranslation();
			entity.setBodyMd(bodyMd);
			return entity;
		}

		/** 一项都没填 */
		public boolean isEmpty() {
			return bodyMd == null;
		}

	}

}
