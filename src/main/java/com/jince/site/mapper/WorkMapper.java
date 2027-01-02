package com.jince.site.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.jince.site.entity.Work;
import com.jince.site.entity.WorkTranslation;
import com.jince.site.support.SiteLanguage;

/**
 * works 表和它的翻译表的读写。SQL 写在 resources/mapper/WorkMapper.xml 里。
 * 参数里有 language 的查询给公开页面用，会带上这种语言的翻译；没有的给管理后台用，只有中文。
 */
@Mapper
public interface WorkMapper {

	/** 全部作品，按排序数字、年份排列 */
	List<Work> findAllWithTranslation(@Param("language") SiteLanguage language);

	/** 排在最前面的几个 */
	List<Work> findTop(@Param("limit") int limit, @Param("language") SiteLanguage language);

	Work findBySlug(@Param("slug") String slug, @Param("language") SiteLanguage language);

	List<Work> findAll();

	Work findById(@Param("id") Long id);

	/** 使用这个网址名的作品数量。excludeId 不为空时，不把这一个算在内 */
	int countBySlug(@Param("slug") String slug, @Param("excludeId") Long excludeId);

	int insert(Work work);

	int update(Work work);

	int delete(@Param("id") Long id);

	/** 一种语言的翻译，供管理后台编辑。没有时返回 null */
	WorkTranslation findTranslation(@Param("id") Long id, @Param("language") SiteLanguage language);

	int insertTranslation(@Param("id") Long id, @Param("language") SiteLanguage language,
			@Param("translation") WorkTranslation translation);

	/** 删除全部语言的翻译 */
	int deleteTranslations(@Param("id") Long id);

}
