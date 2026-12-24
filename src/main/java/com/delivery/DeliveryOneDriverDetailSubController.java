package com.delivery;

import java.io.IOException;
import java.util.ArrayList;

import com.driver.DriverDTO;
import com.driver.DriverInterface;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;


//배송기사 한 명의 배송목록 1개의 상세보기
public class DeliveryOneDriverDetailSubController implements DriverInterface {

	@Override
	public String execute(HttpServletRequest request, DriverDTO dto) throws ServletException, IOException {
		HttpSession session  = request.getSession();
		String loginId = (String) session.getAttribute("loginID");
		String tr_num = request.getParameter("trackingNo"); 
		DeliverySVC driverService = new DeliverySVC(request.getServletContext());
		
		ArrayList<Object> delivery = driverService.getDetail(loginId, tr_num);

		request.setAttribute("delivery", delivery);
		return "/driver/detail";
	}

}
