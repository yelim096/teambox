package com.driver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.delivery.DeliverySVC;
import com.support.TestDatabase;

class LoginPasswordTest {
	private DeliverySVC adminService;
	private DriverService driverService;

	@BeforeEach
	void setUp() throws Exception {
		TestDatabase.reset();
		adminService = new DeliverySVC(TestDatabase.servletContext());
		driverService = new DriverService(TestDatabase.servletContext());
	}

	@Test
	@DisplayName("예시 계정은 맞는 비밀번호로만 로그인된다")
	void loginChecksPassword() {
		assertNotNull(adminService.ad_login("admin", "admin-example"));
		assertNull(adminService.ad_login("admin", "wrong"));
		assertNull(adminService.ad_login("admin", "ADMIN-EXAMPLE"), "대소문자를 구분해야 한다");
		assertNull(adminService.ad_login("nobody", "admin-example"));

		assertNotNull(driverService.login("driver01", "driver-example"));
		assertNull(driverService.login("driver01", "wrong"));
	}

	@Test
	@DisplayName("기사를 등록하면 해시가 저장되고 그 비밀번호로 로그인된다")
	void registeredDriverCanLogIn() throws Exception {
		assertEquals(1, driverService.driverInsert(driver("driver02", "first-pass1!")));

		assertTrue(savedPassword("driver02").startsWith("$2a$"));
		assertNotNull(driverService.login("driver02", "first-pass1!"));
		assertNull(driverService.login("driver02", savedPassword("driver02")), "저장된 해시로는 로그인할 수 없다");
	}

	@Test
	@DisplayName("비밀번호를 바꾸면 새 비밀번호로만 로그인되고, 다른 정보만 바꾸면 그대로다")
	void changingPassword() throws Exception {
		DriverDTO dto = driver("driver02", "first-pass1!");
		driverService.driverInsert(dto);

		dto.setPassword("second-pass2@");
		assertEquals(1, driverService.driverUpdate(dto, true));
		assertNull(driverService.login("driver02", "first-pass1!"));
		assertNotNull(driverService.login("driver02", "second-pass2@"));

		dto.setPassword(null);
		dto.setDriver_nm("새이름");
		assertEquals(1, driverService.driverUpdate(dto, false));
		assertNotNull(driverService.login("driver02", "second-pass2@"));
	}

	@Test
	@DisplayName("평문이 남아 있는 계정은 로그인되지 않는다")
	void plainTextPasswordIsRejected() throws Exception {
		TestDatabase.execute("UPDATE driver_list SET password='plain' WHERE login_id='driver01'");

		assertNull(driverService.login("driver01", "plain"));
	}

	private static DriverDTO driver(String loginId, String password) {
		DriverDTO dto = new DriverDTO();
		dto.setLogin_id(loginId);
		dto.setPassword(password);
		dto.setDriver_nm("기사B");
		dto.setDriver_tel("010-0000-0006");
		dto.setSpot_code("S001");
		dto.setDriver_status("재직");
		return dto;
	}

	private static String savedPassword(String loginId) throws Exception {
		return TestDatabase.queryString("SELECT password FROM driver_list WHERE login_id=?", loginId);
	}
}
