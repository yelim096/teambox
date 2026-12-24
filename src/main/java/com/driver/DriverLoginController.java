package com.driver;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class DriverLoginController implements DriverInterface{

	@Override
	public String execute(HttpServletRequest request, DriverDTO dto) {
		
		String moveUrl = "redirect:/login";
		String method = request.getMethod();

		if (method.equals("POST")) {
			DriverService svc = new DriverService(request.getServletContext());
			DriverListDTO vo = svc.login(dto.getLogin_id(), dto.getPassword());
			
			// 로그인 성공시
			if(vo != null) { 
				HttpSession session = request.getSession();
				
				// 세션에 아이디 저장 로그인 유지
				session.setAttribute("driverNo", vo.getDriver_no());
				session.setAttribute("loginID", vo.getLogin_id());
				session.setAttribute("loginName", vo.getDriver_nm());
				
				//배송기사 메인 페이지로 이동
				moveUrl = "/driver/index.driver";
			}
		}			
		return moveUrl;
	}

}
