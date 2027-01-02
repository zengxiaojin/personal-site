package com.jince.site.entity;

import lombok.Data;

/**
 * 喜欢的东西的一种翻译（like_item_translations 表）。
 * 没有翻译的项目是 null。
 */
@Data
public class LikeItemTranslation {

	private String category;

	private String title;

	private String note;

}
