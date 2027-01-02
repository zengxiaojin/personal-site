package com.jince.site.entity;

import lombok.Data;

/**
 * 历程的一种翻译（journey_entry_translations 表）。
 * 没有翻译的项目是 null。
 */
@Data
public class JourneyEntryTranslation {

	private String title;

	private String description;

}
