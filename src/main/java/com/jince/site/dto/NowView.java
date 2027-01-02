package com.jince.site.dto;

import java.time.OffsetDateTime;

/**
 * 公开页面显示用的近况。
 *
 * @param html 转换成 HTML 的内容
 */
public record NowView(OffsetDateTime createdAt, LocalizedText html) {
}
