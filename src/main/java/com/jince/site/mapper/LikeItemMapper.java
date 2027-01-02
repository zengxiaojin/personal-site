package com.jince.site.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.jince.site.entity.LikeItem;
import com.jince.site.entity.LikeItemTranslation;
import com.jince.site.support.SiteLanguage;

/**
 * like_items 表和它的翻译表的读写。SQL 写在 resources/mapper/LikeItemMapper.xml 里。
 * 参数里有 language 的查询给公开页面用，会带上这种语言的翻译；没有的给管理后台用，只有中文。
 */
@Mapper
public interface LikeItemMapper {

	/** 全部，按类别、排序数字排列 */
	List<LikeItem> findAllWithTranslation(@Param("language") SiteLanguage language);

	/** 最近添加的几个 */
	List<LikeItem> findRecent(@Param("limit") int limit, @Param("language") SiteLanguage language);

	List<LikeItem> findAll();

	LikeItem findById(@Param("id") Long id);

	int insert(LikeItem item);

	int update(LikeItem item);

	int delete(@Param("id") Long id);

	/** 一种语言的翻译，供管理后台编辑。没有时返回 null */
	LikeItemTranslation findTranslation(@Param("id") Long id, @Param("language") SiteLanguage language);

	int insertTranslation(@Param("id") Long id, @Param("language") SiteLanguage language,
			@Param("translation") LikeItemTranslation translation);

	/** 删除全部语言的翻译 */
	int deleteTranslations(@Param("id") Long id);

}
