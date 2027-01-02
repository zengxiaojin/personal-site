package com.jince.site.config;

import java.io.IOException;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.jince.site.support.SiteLanguage;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 处理网址开头的语言：把 /ja、/en 当作网站的根目录，
 * 后面的 Controller 和模板就不用关心语言。
 * 必须排在登录检查前面，否则 /ja/admin 不会被当成后台来保护。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class LanguageFilter extends OncePerRequestFilter {

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String path = request.getRequestURI();
		String prefix = SiteLanguage.fromPath(path).getPrefix();

		if (prefix.isEmpty()) {
			// 中文：原样放行
			chain.doFilter(request, response);
		}
		else if (path.equals(prefix)) {
			// 只写了 /ja：跳到 /ja/
			response.sendRedirect(prefix + "/");
		}
		else {
			chain.doFilter(new PrefixedRequest(request, prefix), response);
		}
	}

	/**
	 * 包在原来的请求外面，只改一个答案：网站的根目录是 /ja。
	 */
	private static class PrefixedRequest extends HttpServletRequestWrapper {

		private final String prefix;

		PrefixedRequest(HttpServletRequest request, String prefix) {
			super(request);
			this.prefix = prefix;
		}

		@Override
		public String getContextPath() {
			return prefix;
		}

	}

}