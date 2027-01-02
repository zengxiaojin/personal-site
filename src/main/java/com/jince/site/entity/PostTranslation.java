package com.jince.site.entity;

import lombok.Data;

/**
 * 文章的一种翻译（post_translations 表）。
 * 没有翻译的项目是 null。
 */
@Data
public class PostTranslation {

	private String title;

	private String summary;

	private String bodyMd;

}
