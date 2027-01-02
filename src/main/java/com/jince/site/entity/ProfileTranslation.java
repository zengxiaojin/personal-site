package com.jince.site.entity;

import lombok.Data;

/**
 * 个人信息的一种翻译（profile_translations 表）。
 * 没有翻译的项目是 null。
 */
@Data
public class ProfileTranslation {

	private String name;

	private String intro;

	private String aboutMd;

}
