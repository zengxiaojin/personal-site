package com.jince.site.form;

import java.util.Map;

import com.jince.site.entity.JourneyEntry;
import com.jince.site.entity.JourneyEntryTranslation;
import com.jince.site.support.SiteLanguage;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理后台里历程表单的输入内容。
 */
@Data
public class JourneyEntryForm {

	@NotNull(message = "请填写年份")
	@Min(value = 1900, message = "年份不正确")
	@Max(value = 2200, message = "年份不正确")
	private Integer year;

	@Min(value = 1, message = "月份要在 1 到 12 之间")
	@Max(value = 12, message = "月份要在 1 到 12 之间")
	private Integer month;

	@NotBlank(message = "请填写发生了什么")
	@Size(max = 200, message = "不能超过 200 个字")
	private String title;

	private String description;

	/** 日文和英文的翻译，都可以不填 */
	private Map<SiteLanguage, @Valid Translation> translations = SiteLanguage.blankTranslations(Translation::new);

	public static JourneyEntryForm from(JourneyEntry entry) {
		JourneyEntryForm form = new JourneyEntryForm();
		form.setYear(entry.getYear());
		form.setMonth(entry.getMonth());
		form.setTitle(entry.getTitle());
		form.setDescription(entry.getDescription());
		return form;
	}

	public void applyTo(JourneyEntry entry) {
		entry.setYear(year);
		entry.setMonth(month);
		entry.setTitle(title);
		entry.setDescription(description);
	}

	/**
	 * 历程的一种语言的翻译。留空的项目会显示中文。
	 */
	@Data
	public static class Translation {

		@Size(max = 200, message = "不能超过 200 个字")
		private String title;

		private String description;

		public static Translation from(JourneyEntryTranslation entity) {
			Translation translation = new Translation();
			translation.setTitle(entity.getTitle());
			translation.setDescription(entity.getDescription());
			return translation;
		}

		public JourneyEntryTranslation toEntity() {
			JourneyEntryTranslation entity = new JourneyEntryTranslation();
			entity.setTitle(title);
			entity.setDescription(description);
			return entity;
		}

		/** 一项都没填 */
		public boolean isEmpty() {
			return title == null && description == null;
		}

	}

}
