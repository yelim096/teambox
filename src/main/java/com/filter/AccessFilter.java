package com.filter;

import java.io.IOException;
import java.util.Set;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// 로그인과 권한을 확인한다.
// 아래 목록에 없는 주소는 모두 관리자만 쓸 수 있다. 주소를 새로 만들고 목록에 넣지 않아도 열려 있지 않게 하기 위해서다.
@WebFilter({ "*.delivery", "*.driver", "/driver/*", "/driverImages/*", "/spot/*", "/notice/*" })
public class AccessFilter implements Filter {

	// 로그인하지 않아도 되는 주소
	private static final Set<String> OPEN = Set.of(
			"/AdminLogin.delivery",
			"/driver_login.driver");

	// 배송기사가 쓰는 주소
	private static final Set<String> DRIVER = Set.of(
			"/driver/index.driver",
			"/driver/myinfo.driver",
			"/DeliveryOneDriverList.driver",
			"/DeliveryOneDriverDetail.driver",
			"/DeliveryOneDriverUpdateStatus.driver",
			"/driver/notice_list",
			"/driver/notice_detail");

	// 관리자와 배송기사가 함께 쓰는 주소
	private static final Set<String> SHARED = Set.of(
			"/driverImages",
			"/logout.delivery",
			"/logout.driver");

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse res = (HttpServletResponse) response;
		String url = req.getServletPath();

		if (OPEN.contains(url)) {
			chain.doFilter(request, response);
			return;
		}

		HttpSession session = req.getSession(false);
		boolean admin = session != null && "ADMIN".equals(session.getAttribute("role"));
		boolean driver = session != null && session.getAttribute("driverNo") != null;

		// 로그인하지 않았거나 세션이 만료되면 로그인 화면으로 이동
		if (!admin && !driver) {
			res.sendRedirect(req.getContextPath() + "/login.jsp");
			return;
		}

		boolean allowed;
		if (SHARED.contains(url)) allowed = true;
		else if (DRIVER.contains(url)) allowed = driver;
		else allowed = admin;

		if (!allowed) {
			res.sendError(HttpServletResponse.SC_FORBIDDEN, "이 화면을 볼 권한이 없습니다.");
			return;
		}

		chain.doFilter(request, response);
	}
}
