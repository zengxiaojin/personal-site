package com.jince.site;

import java.time.OffsetDateTime;

import com.jince.site.dto.PostView;
import com.jince.site.dto.ProfileView;
import com.jince.site.entity.Post;
import com.jince.site.entity.PostStatus;
import com.jince.site.entity.Profile;
import com.jince.site.support.SiteLanguage;

/**
 * 测试里反复用到的示例数据。
 */
public final class TestData {

	private TestData() {
	}

	public static ProfileView profile() {
		Profile profile = new Profile();
		profile.setId(1);
		profile.setName("测试用户");
		profile.setIntro("这是测试用的自我介绍。");
		profile.setAboutMd("关于我。");
		return ProfileView.of(profile, SiteLanguage.ZH);
	}

	public static Post publishedPost(String slug, String title, OffsetDateTime publishedAt) {
		Post post = new Post();
		post.setId(1L);
		post.setSlug(slug);
		post.setTitle(title);
		post.setBodyMd("正文的**内容**。");
		post.setStatus(PostStatus.PUBLISHED);
		post.setPublishedAt(publishedAt);
		post.setCreatedAt(publishedAt);
		post.setUpdatedAt(publishedAt);
		return post;
	}

	/** 公开页面显示用的文章 */
	public static PostView postView(String slug, String title, OffsetDateTime publishedAt) {
		return PostView.of(publishedPost(slug, title, publishedAt), SiteLanguage.ZH);
	}

}
