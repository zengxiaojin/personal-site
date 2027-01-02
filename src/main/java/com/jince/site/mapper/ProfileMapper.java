package com.jince.site.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.jince.site.entity.Profile;
import com.jince.site.entity.ProfileTranslation;
import com.jince.site.support.SiteLanguage;

/**
 * profile 表和它的翻译表的读写。SQL 写在 resources/mapper/ProfileMapper.xml 里。
 * 参数里有 language 的查询给公开页面用，会带上这种语言的翻译；没有的给管理后台用，只有中文。
 */
@Mapper
public interface ProfileMapper {

	Profile findWithTranslation(@Param("language") SiteLanguage language);

	Profile find();

	int update(Profile profile);

	/** 一种语言的翻译，供管理后台编辑。没有时返回 null */
	ProfileTranslation findTranslation(@Param("language") SiteLanguage language);

	int insertTranslation(@Param("language") SiteLanguage language,
			@Param("translation") ProfileTranslation translation);

	/** 删除全部语言的翻译 */
	int deleteTranslations();

}
