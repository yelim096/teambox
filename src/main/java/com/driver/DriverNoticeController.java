package com.driver;

import java.io.IOException;
import java.util.List;

import com.notice.NoticeDTO;
import com.notice.NoticeService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet({ "/driver/notice_list", "/driver/notice_detail" })
public class DriverNoticeController extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private NoticeService noticeService;

	@Override
	public void init() throws ServletException {
		noticeService = new NoticeService(getServletContext());
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		response.setCharacterEncoding("UTF-8");

		String path = request.getServletPath();
		String contextPath = request.getContextPath();


		// 공지사항 목록
		if ("/driver/notice_list".equals(path)) {
			int page = 1;
			int limit = 10;
			int pageLimit = 5;

			String pageParam = request.getParameter("page");
			String keyword = request.getParameter("keyword");
			String ajax = request.getParameter("ajax");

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

			if (keyword == null) {
				keyword = "";
			} else {
				keyword = keyword.trim();
			}

			int totalListCnt;

			if (keyword.isEmpty()) {
				totalListCnt = noticeService.getListCount();
			} else {
				totalListCnt = noticeService.getSearchListCount(keyword);
			}

			int maxPage = (int) Math.ceil((double) totalListCnt / limit);

			if (maxPage == 0) {
				page = 1;
			} else if (page > maxPage) {
				page = maxPage;
			}

			List<NoticeDTO> noticeList;

			if (keyword.isEmpty()) {
				noticeList = noticeService.noticeList(page, limit);
			} else {
				noticeList = noticeService.searchNoticeList(page, limit, keyword);
			}

			int startPage = ((page - 1) / pageLimit) * pageLimit + 1;
			int endPage = startPage + pageLimit - 1;

			if (endPage > maxPage) {
				endPage = maxPage;
			}


			request.setAttribute("noticeList", noticeList);
			request.setAttribute("currentPage", page);
			request.setAttribute("maxPage", maxPage);
			request.setAttribute("startPage", startPage);
			request.setAttribute("endPage", endPage);
			request.setAttribute("totalListCnt", totalListCnt);
			request.setAttribute("keyword", keyword);

			// 비동기 요청
			if ("true".equals(ajax)) {
				response.setContentType("text/html;charset=UTF-8");
				request.getRequestDispatcher("/WEB-INF/driver/notice_list_ajax.jsp").forward(request, response);
				return;
			}

			// 일반 요청
			request.getRequestDispatcher("/WEB-INF/driver/notice_list.jsp").forward(request, response);
			return;
		}

		// 공지사항 상세
		else if ("/driver/notice_detail".equals(path)) {
			String nidParam = request.getParameter("nid");

			if (nidParam == null || nidParam.isBlank()) {
				response.sendRedirect(contextPath + "/driver/notice_list");
				return;
			}

			int nid;

			try {
				nid = Integer.parseInt(nidParam);
			} catch (NumberFormatException e) {
				response.sendRedirect(contextPath + "/driver/notice_list");
				return;
			}

			NoticeDTO notice = noticeService.getNotice(nid);

			if (notice == null) {
				response.sendRedirect(contextPath + "/driver/notice_list");
				return;
			}

			request.setAttribute("notice", notice);
			request.getRequestDispatcher("/WEB-INF/driver/notice_detail.jsp").forward(request, response);
			return;
		}

		response.sendRedirect(contextPath + "/driver/notice_list");
	}
}