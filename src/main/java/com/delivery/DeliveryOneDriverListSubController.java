package com.delivery;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.driver.DriverDTO;
import com.driver.DriverInterface;
import com.driver.DriverService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

//배송기사 1명의 배송목록리스트
public class DeliveryOneDriverListSubController implements DriverInterface {

	@Override
	public String execute(HttpServletRequest request, DriverDTO dto) throws ServletException, IOException {
		 HttpSession session = request.getSession();
		 DriverService driverService = new DriverService(request.getServletContext());
		 DeliverySVC deliveryService = new DeliverySVC(request.getServletContext());
		 Integer driverNO = (Integer) session.getAttribute("driverNo");
		 
		 String moveUrl = "redirect:/login";
		 
		 if (driverNO != null) {
			 DriverDTO loginDriver = driverService.selectDriver(driverNO);
	         String driverId = loginDriver.getLogin_id();
	         String status = request.getParameter("status");
	         if (status == null) status = "ALL";

	         int page = 1;
	         if (request.getParameter("page") != null) {
	             page = Integer.parseInt(request.getParameter("page"));
	         }
	         
	         int pageSize = 10; 
	         int startRow = (page - 1) * pageSize;

	         
	         int totalCount = driverService.getCount(driverId, "ALL");
	         int readyCount = driverService.getCount(driverId, "배송준비중");
	         int ingCount = driverService.getCount(driverId, "배송중");
	         int doneCount = driverService.getCount(driverId, "배송완료");
	         
	         int currentStatusCount = driverService.getCount(driverId, status);
	         int maxPage = (int) Math.ceil((double) currentStatusCount / pageSize);

	         List<ArrayList<Object>> list = deliveryService.getTodayDeliveries(driverId, startRow, pageSize, status);
	         request.setAttribute("deliveryList", list);
	         request.setAttribute("loginDriver", loginDriver); 
	         request.setAttribute("totalCount", totalCount);
	         request.setAttribute("readyCount", readyCount);
	         request.setAttribute("ingCount", ingCount);
	         request.setAttribute("doneCount", doneCount);
	         request.setAttribute("page", page);
	         request.setAttribute("maxPage", maxPage == 0 ? 1 : maxPage);
	         moveUrl = "/driver/list";
         }
		return moveUrl;
	}

}
