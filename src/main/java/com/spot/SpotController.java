package com.spot;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/spot/*")
public class SpotController extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private SpotService spotService;

	@Override
	public void init() throws ServletException {
		spotService = new SpotService(getServletContext());
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		String path = request.getPathInfo();
		String contextPath = request.getContextPath();

		System.out.println("SPOT GET 요청 : " + path);

		// 지점 목록
		if ("/spot_list".equals(path)) {

			int page = 1;
			int limit = 10;
			int pageLimit = 5;

			String pageParam = request.getParameter("page");
			String status = request.getParameter("status");
			String keyword = request.getParameter("keyword");
			String ajax = request.getParameter("ajax");

			// 페이지 처리
			if (pageParam != null && !pageParam.isBlank()) {
				try {
					page = Integer.parseInt(pageParam);
				} catch (NumberFormatException e) {
					page = 1;
				}
			}

			if (page < 1) {
				page = 1;
			}

			// 검색어 처리
			if (keyword == null) {
				keyword = "";
			} else {
				keyword = keyword.trim();
			}

			// 상태 처리
			if (!"Y".equals(status) && !"N".equals(status)) {
				status = "";
			}

			int totalListCnt;

			// 전체
			if (status.isEmpty() && keyword.isEmpty()) {
				totalListCnt = spotService.getListCount();
			}
			// 상태만
			else if (!status.isEmpty() && keyword.isEmpty()) {
				totalListCnt = spotService.getListCount(status);
			}
			// 검색만
			else if (status.isEmpty()) {
				totalListCnt = spotService.getSearchListCount(keyword);
			}
			// 상태 + 검색
			else {
				totalListCnt = spotService.getStatusSearchListCount(status, keyword);
			}

			int maxPage = (int) Math.ceil((double) totalListCnt / limit);

			if (maxPage == 0) {
				page = 1;
			} else if (page > maxPage) {
				page = maxPage;
			}

			List<SpotDTO> spotList;

			// 전체 목록
			if (status.isEmpty() && keyword.isEmpty()) {
				spotList = spotService.spotList(page, limit);
			}
			// 상태만
			else if (!status.isEmpty() && keyword.isEmpty()) {
				spotList = spotService.spotList(page, limit, status);
			}
			// 검색만
			else if (status.isEmpty()) {
				spotList = spotService.searchSpotList(page, limit, keyword);
			}
			// 상태 + 검색
			else {
				spotList = spotService.statusSearchSpotList(page, limit, status, keyword);
			}

			int startPage = ((page - 1) / pageLimit) * pageLimit + 1;
			int endPage = startPage + pageLimit - 1;

			if (endPage > maxPage) {
				endPage = maxPage;
			}

			System.out.println("==============================");
			System.out.println("현재 페이지 : " + page);
			System.out.println("전체 지점 개수 : " + totalListCnt);
			System.out.println("현재 목록 개수 : " + spotList.size());
			System.out.println("maxPage : " + maxPage);
			System.out.println("startPage : " + startPage);
			System.out.println("endPage : " + endPage);
			System.out.println("status : " + status);
			System.out.println("keyword : " + keyword);
			System.out.println("ajax : " + ajax);
			System.out.println("==============================");

			request.setAttribute("spotList", spotList);
			request.setAttribute("currentPage", page);
			request.setAttribute("maxPage", maxPage);
			request.setAttribute("startPage", startPage);
			request.setAttribute("endPage", endPage);
			request.setAttribute("totalListCnt", totalListCnt);
			request.setAttribute("status", status);
			request.setAttribute("keyword", keyword);

			if ("true".equals(ajax)) {
				response.setContentType("text/html;charset=UTF-8");
				request.getRequestDispatcher("/WEB-INF/spot/spot_list_ajax.jsp").forward(request, response);
				return;
			}

			request.getRequestDispatcher("/WEB-INF/spot/spot_list.jsp").forward(request, response);

			return;
		}

		// 지점 등록
		else if ("/spot_create".equals(path)) {
			request.getRequestDispatcher("/WEB-INF/spot/spot_create.jsp").forward(request, response);
		}

		// 지점 상세
		else if ("/spot_detail".equals(path)) {

			int sid = Integer.parseInt(request.getParameter("sid"));

			SpotDTO spot = spotService.getSpot(sid);

			if (spot == null) {
				response.sendRedirect(contextPath + "/spot/spot_list");
				return;
			}

			request.setAttribute("spot", spot);

			request.getRequestDispatcher("/WEB-INF/spot/spot_detail.jsp").forward(request, response);
		}

		// 지점 수정 페이지
		else if ("/spot_update".equals(path)) {

			int sid = Integer.parseInt(request.getParameter("sid"));

			SpotDTO spot = spotService.getSpot(sid);

			if (spot == null) {
				response.sendRedirect(contextPath + "/spot/spot_list");
				return;
			}

			request.setAttribute("spot", spot);

			request.getRequestDispatcher("/WEB-INF/spot/spot_update.jsp").forward(request, response);
		}

		// 지점 삭제
		else if ("/spot_delete".equals(path)) {

			int sid = Integer.parseInt(request.getParameter("sid"));

			int result = spotService.deleteSpot(sid);

			System.out.println("지점 삭제 결과 : " + result);

			response.sendRedirect(contextPath + "/spot/spot_list");
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		String path = request.getPathInfo();
		String contextPath = request.getContextPath();

		System.out.println("SPOT POST 요청 : " + path);

		// 지점 등록
		if ("/spot_create".equals(path)) {

			String spotCode = request.getParameter("spotCode");
			String spotName = request.getParameter("spotName");
			String manager = request.getParameter("manager");
			String phone = request.getParameter("phone");
			String address = request.getParameter("address");
			String regDate = request.getParameter("regDate");
			String status = request.getParameter("status");
			String memo = request.getParameter("memo");

			SpotDTO spot = new SpotDTO();

			spot.setSpotCode(spotCode);
			spot.setSpotName(spotName);
			spot.setManager(manager);
			spot.setPhone(phone);
			spot.setAddress(address);
			spot.setRegDate(regDate);
			spot.setStatus(status);
			spot.setMemo(memo);

			int result = spotService.createSpot(spot);

			System.out.println("지점 등록 결과 : " + result);

			if (result > 0) {
				response.sendRedirect(contextPath + "/spot/spot_list");
			} else {
				response.sendRedirect(contextPath + "/spot/spot_create");
			}
		}

		// 지점 수정
		else if ("/spot_update".equals(path)) {

			int sid = Integer.parseInt(request.getParameter("sid"));

			String spotCode = request.getParameter("spotCode");
			String old_spotCode = request.getParameter("old_spotCode");
			String spotName = request.getParameter("spotName");
			String manager = request.getParameter("manager");
			String phone = request.getParameter("phone");
			String address = request.getParameter("address");
			String regDate = request.getParameter("regDate");
			String status = request.getParameter("status");
			String memo = request.getParameter("memo");

			SpotDTO spot = new SpotDTO();

			spot.setSid(sid);
			spot.setSpotCode(spotCode);
			spot.setOld_spotCode(old_spotCode);
			spot.setSpotName(spotName);
			spot.setManager(manager);
			spot.setPhone(phone);
			spot.setAddress(address);
			spot.setRegDate(regDate);
			spot.setStatus(status);
			spot.setMemo(memo);

			int result = spotService.updateSpot(spot);

			System.out.println("지점 수정 결과 : " + result);

			if (result > 0) {
				response.sendRedirect(contextPath + "/spot/spot_detail?sid=" + sid);
			} else {
				response.sendRedirect(contextPath + "/spot/spot_update?sid=" + sid);
			}
		}
	}
}