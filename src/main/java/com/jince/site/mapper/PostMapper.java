package com.jince.site.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.jince.site.entity.Post;
import com.jince.site.entity.PostTranslation;
import com.jince.site.support.SiteLanguage;

/**
 * posts 表和它的翻译表的读写。SQL 写在 resources/mapper/PostMapper.xml 里。
 * 参数里有 language 的查询给公开页面用，会带上这种语言的翻译；没有的给管理后台用，只有中文。
 */
@Mapper
public interface PostMapper {

	/** 已发布的全部文章，新的在前 */
	List<Post> findPublished(@Param("language") SiteLanguage language);

	/** 已发布的最新几篇 */
	List<Post> findLatestPublished(@Param("limit") int limit, @Param("language") SiteLanguage language);

	Post findPublishedBySlug(@Param("slug") String slug, @Param("language") SiteLanguage language);

	/** 全部文章（包括草稿） */
	List<Post> findAll();

	Post findById(@Param("id") Long id);

	/** 使用这个网址名的文章数量。excludeId 不为空时，不把这一篇算在内 */
	int countBySlug(@Param("slug") String slug, @Param("excludeId") Long excludeId);

	int insert(Post post);

	int update(Post post);

	int delete(@Param("id") Long id);

	/** 一种语言的翻译，供管理后台编辑。没有时返回 null */
	PostTranslation findTranslation(@Param("id") Long id, @Param("language") SiteLanguage language);

	int insertTranslation(@Param("id") Long id, @Param("language") SiteLanguage language,
			@Param("translation") PostTranslation translation);

	/** 删除全部语言的翻译 */
	int deleteTranslations(@Param("id") Long id);

}
