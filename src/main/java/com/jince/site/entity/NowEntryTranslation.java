package com.jince.site.entity;

import lombok.Data;

/**
 * 近况的一种翻译（now_entry_translations 表）。
 * 没有翻译的项目是 null。
 */
@Data
public class NowEntryTranslation {

	private String bodyMd;

}
