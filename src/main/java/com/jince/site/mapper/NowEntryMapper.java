package com.jince.site.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.jince.site.entity.NowEntry;
import com.jince.site.entity.NowEntryTranslation;
import com.jince.site.support.SiteLanguage;

/**
 * now_entries 表和它的翻译表的读写。SQL 写在 resources/mapper/NowEntryMapper.xml 里。
 * 参数里有 language 的查询给公开页面用，会带上这种语言的翻译；没有的给管理后台用，只有中文。
 */
@Mapper
public interface NowEntryMapper {

	/** 全部近况，新的在前 */
	List<NowEntry> findAllWithTranslation(@Param("language") SiteLanguage language);

	/** 最新的一条。一条都没有时返回 null */
	NowEntry findLatestWithTranslation(@Param("language") SiteLanguage language);

	List<NowEntry> findAll();

	/** 最新的一条。一条都没有时返回 null */
	NowEntry findLatest();

	NowEntry findById(@Param("id") Long id);

	int insert(NowEntry entry);

	int update(NowEntry entry);

	int delete(@Param("id") Long id);

	/** 一种语言的翻译，供管理后台编辑。没有时返回 null */
	NowEntryTranslation findTranslation(@Param("id") Long id, @Param("language") SiteLanguage language);

	int insertTranslation(@Param("id") Long id, @Param("language") SiteLanguage language,
			@Param("translation") NowEntryTranslation translation);

	/** 删除全部语言的翻译 */
	int deleteTranslations(@Param("id") Long id);

}
