package com.jince.site.entity;

import lombok.Data;

/**
 * 作品的一种翻译（work_translations 表）。
 * 没有翻译的项目是 null。
 */
@Data
public class WorkTranslation {

	private String title;

	private String summary;

	private String bodyMd;

}
