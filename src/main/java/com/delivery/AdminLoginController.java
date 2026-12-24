package com.delivery;

import com.driver.DriverService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class AdminLoginController implements DeliveryInterface {

	@Override
	public String execute(DeliveryDTO dto, DeliveryHistoryDTO vo ,HttpServletRequest request) {
		String returnUrl = "redirect:/login";
		String method = request.getMethod();
		if(method.equals("POST")) {
			DeliverySVC svc = new DeliverySVC(request.getServletContext());
			AdminDTO admin = svc.ad_login(
					request.getParameter("login_id"),
					request.getParameter("password")
					);
			
			if(admin != null) {
				HttpSession session = request.getSession();
				session.setAttribute("loginId", admin.getLogin_id());
				session.setAttribute("loginName", admin.getAdmin_nm());
				session.setAttribute("role", "ADMIN");
				// 세션 유지시간 30분
	            //session.setMaxInactiveInterval(30 * 60);

				//대시보드 기사 수 가져오기
				DriverService driverService = new DriverService(request.getServletContext());
				int driverTotal = driverService.getDriverListCount();
				request.setAttribute("driverTotal", driverTotal);
                returnUrl = "/delivery_Index.delivery";
			}				
		}
		

		return returnUrl;
	}

}
