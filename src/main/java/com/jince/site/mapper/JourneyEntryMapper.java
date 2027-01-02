package com.jince.site.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.jince.site.entity.JourneyEntry;
import com.jince.site.entity.JourneyEntryTranslation;
import com.jince.site.support.SiteLanguage;

/**
 * journey_entries 表和它的翻译表的读写。SQL 写在 resources/mapper/JourneyEntryMapper.xml 里。
 * 参数里有 language 的查询给公开页面用，会带上这种语言的翻译；没有的给管理后台用，只有中文。
 */
@Mapper
public interface JourneyEntryMapper {

	/** 全部历程，新的在前 */
	List<JourneyEntry> findAllWithTranslation(@Param("language") SiteLanguage language);

	/** 最近的几件事 */
	List<JourneyEntry> findRecent(@Param("limit") int limit, @Param("language") SiteLanguage language);

	List<JourneyEntry> findAll();

	JourneyEntry findById(@Param("id") Long id);

	int insert(JourneyEntry entry);

	int update(JourneyEntry entry);

	int delete(@Param("id") Long id);

	/** 一种语言的翻译，供管理后台编辑。没有时返回 null */
	JourneyEntryTranslation findTranslation(@Param("id") Long id, @Param("language") SiteLanguage language);

	int insertTranslation(@Param("id") Long id, @Param("language") SiteLanguage language,
			@Param("translation") JourneyEntryTranslation translation);

	/** 删除全部语言的翻译 */
	int deleteTranslations(@Param("id") Long id);

}
