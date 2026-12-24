package com.driver;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.delivery.DeliverySVC;
import com.notice.NoticeDTO;
import com.notice.NoticeService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class DriverIndexController implements DriverInterface {

	@Override
	public String execute(HttpServletRequest request, DriverDTO dto) throws ServletException, IOException {

		HttpSession session = request.getSession();

		DriverService driverService = new DriverService(request.getServletContext());
		NoticeService noticeService = new NoticeService(request.getServletContext());
		DeliverySVC deliveryService = new DeliverySVC(request.getServletContext());

		Integer driverNO = (Integer) session.getAttribute("driverNo");

		String moveUrl = "redirect:/login";

		if (driverNO != null) {

			// 로그인한 배송기사 정보
			DriverDTO loginDriver = driverService.selectDriver(driverNO);

			String driverId = loginDriver.getLogin_id();

			// 오늘 배송 목록
			List<ArrayList<Object>> list = deliveryService.getTodayDeliveries(driverId,  0, 5, "ALL");

			// 배송 건수
			int totalCount = driverService.getCount(driverId, "ALL");

			int readyCount = driverService.getCount(driverId, "배송준비중");

			int ingCount = driverService.getCount(driverId, "배송중");

			int doneCount = driverService.getCount(driverId, "배송완료");

			// 최신 공지사항 3개 조회
			List<NoticeDTO> noticeList = noticeService.dashboardNoticeList();

			// JSP 전달
			request.setAttribute("deliveryList", list);
			request.setAttribute("loginDriver", loginDriver);

			request.setAttribute("totalCount", totalCount);
			request.setAttribute("readyCount", readyCount);
			request.setAttribute("ingCount", ingCount);
			request.setAttribute("doneCount", doneCount);

			request.setAttribute("noticeList", noticeList);

			moveUrl = "/driver/index";
		}

		return moveUrl;
	}
}