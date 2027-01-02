package com.jince.site.config;

import java.io.IOException;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.jince.site.support.SiteLanguage;

import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 处理网址开头的语言：把 /zh、/en 当作网站的根目录，
 * 后面的 Controller 和模板就不用关心语言。
 * 必须排在登录检查前面，否则 /zh/admin 不会被当成后台来保护。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class LanguageFilter extends OncePerRequestFilter {

	/** 日文以前的网址前缀。现在日文是默认的语言，没有前缀，以前的链接要跳到新的网址 */
	private static final String OLD_JAPANESE_PREFIX = "/ja";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String path = originalPath(request);
		String prefix = SiteLanguage.fromPath(path).getPrefix();

		if (path.equals(OLD_JAPANESE_PREFIX) || path.startsWith(OLD_JAPANESE_PREFIX + "/")) {
			response.sendRedirect(withoutOldPrefix(path, request.getQueryString()));
		}
		else if (prefix.isEmpty()) {
			// 日文：原样放行
			chain.doFilter(request, response);
		}
		else if (path.equals(prefix)) {
			// 只写了 /zh：跳到 /zh/
			response.sendRedirect(prefix + "/");
		}
		else {
			chain.doFilter(new PrefixedRequest(request, prefix), response);
		}
	}

	/**
	 * 去掉以前的前缀：/ja/about?a=1 变成 /about?a=1。
	 * 开头多余的斜杠也要去掉：浏览器会把 //example.com 当成别的网站。
	 */
	private static String withoutOldPrefix(String path, String query) {
		String newPath = "/" + path.substring(OLD_JAPANESE_PREFIX.length()).replaceFirst("^/+", "");
		return query == null ? newPath : newPath + "?" + query;
	}

	/**
	 * 显示错误页时，请求会在服务器内部转到 /error，这时也要处理语言。
	 */
	@Override
	protected boolean shouldNotFilterErrorDispatch() {
		return false;
	}

	/**
	 * 访问者打开的网址。转到 /error 之后，原来的网址要从 ERROR_REQUEST_URI 里取。
	 */
	public static String originalPath(HttpServletRequest request) {
		String errorPath = (String) request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
		return errorPath != null ? errorPath : request.getRequestURI();
	}

	/**
	 * 包在原来的请求外面，告诉后面的程序：网站的根目录是 /zh。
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

		/** 内部转到的 /error 前面没有 /zh，补上才和根目录对得上 */
		@Override
		public String getRequestURI() {
			String uri = super.getRequestURI();
			return uri.startsWith(prefix + "/") ? uri : prefix + uri;
		}

	}

}