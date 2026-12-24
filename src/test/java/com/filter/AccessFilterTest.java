package com.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.delivery.DeliveryHandler;
import com.driver.DriverHandler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

class AccessFilterTest {
	private static final Map<String, Object> ADMIN = Map.of("role", "ADMIN", "loginId", "admin");
	private static final Map<String, Object> DRIVER = Map.of("driverNo", 1, "loginID", "driver01");

	private static final Set<String> LOGIN = Set.of("/AdminLogin.delivery", "/driver_login.driver");
	private static final Set<String> DRIVER_PAGES = Set.of("/driver/index.driver", "/driver/myinfo.driver",
			"/DeliveryOneDriverList.driver", "/DeliveryOneDriverDetail.driver", "/DeliveryOneDriverUpdateStatus.driver");

	@Test
	@DisplayName("핸들러에 등록된 모든 주소는 로그인 요청을 빼고 권한에 맞게 막힌다")
	void everyRegisteredUrlIsProtected() throws Exception {
		Set<String> urls = new TreeSet<>(new DeliveryHandler().getHandler().keySet());
		urls.addAll(new DriverHandler().getHandler().keySet());

		for (String url : urls) {
			if (LOGIN.contains(url)) {
				assertEquals("통과", request(url, null), url);
				continue;
			}
			boolean driverPage = DRIVER_PAGES.contains(url);
			assertEquals("/login.jsp", request(url, null), url);
			assertEquals(driverPage ? "통과" : "403", request(url, DRIVER), url);
			assertEquals(driverPage ? "403" : "통과", request(url, ADMIN), url);
		}
	}

	@ParameterizedTest
	@ValueSource(strings = { "/spot", "/notice", "/driver/new_page.driver" })
	@DisplayName("지점과 공지 관리, 목록에 없는 새 주소는 관리자만 쓸 수 있다")
	void adminOnly(String url) throws Exception {
		assertEquals("/login.jsp", request(url, null));
		assertEquals("403", request(url, DRIVER));
		assertEquals("통과", request(url, ADMIN));
	}

	@ParameterizedTest
	@ValueSource(strings = { "/driver/notice_list", "/driver/notice_detail" })
	@DisplayName("배송기사용 공지는 배송기사만 쓸 수 있다")
	void driverNotice(String url) throws Exception {
		assertEquals("/login.jsp", request(url, null));
		assertEquals("통과", request(url, DRIVER));
		assertEquals("403", request(url, ADMIN));
	}

	@ParameterizedTest
	@ValueSource(strings = { "/driverImages", "/logout.delivery", "/logout.driver" })
	@DisplayName("기사 사진과 로그아웃은 로그인한 사람이면 쓸 수 있다")
	void shared(String url) throws Exception {
		assertEquals("/login.jsp", request(url, null));
		assertEquals("통과", request(url, DRIVER));
		assertEquals("통과", request(url, ADMIN));
	}

	// 필터를 지난 결과: "통과", 이동한 주소, 오류 코드 중 하나
	private static String request(String url, Map<String, Object> session) throws Exception {
		String[] result = new String[1];
		HttpSession httpSession = session == null ? null : proxy(HttpSession.class, (name, args) -> session.get(args[0]));
		HttpServletRequest request = proxy(HttpServletRequest.class, (name, args) -> switch (name) {
			case "getServletPath" -> url;
			case "getContextPath" -> "";
			case "getSession" -> httpSession;
			default -> throw new UnsupportedOperationException(name);
		});
		HttpServletResponse response = proxy(HttpServletResponse.class, (name, args) -> {
			result[0] = String.valueOf(args[0]);
			return null;
		});
		new AccessFilter().doFilter(request, response, (req, res) -> result[0] = "통과");
		return result[0];
	}

	private interface Call {
		Object invoke(String methodName, Object[] args);
	}

	private static <T> T proxy(Class<T> type, Call call) {
		return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type },
				(proxy, method, args) -> call.invoke(method.getName(), args)));
	}
}
