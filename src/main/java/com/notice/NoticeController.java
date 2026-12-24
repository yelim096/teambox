package com.notice;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/notice/*")
public class NoticeController extends HttpServlet {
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

		String path = request.getPathInfo();
		String contextPath = request.getContextPath();

		System.out.println("GET 요청 : " + path);

		// 공지사항 목록
		if ("/notice_list".equals(path)) {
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

			System.out.println("==============================");
			System.out.println("현재 페이지 : " + page);
			System.out.println("전체 공지 개수 : " + totalListCnt);
			System.out.println("현재 목록 개수 : " + noticeList.size());
			System.out.println("maxPage : " + maxPage);
			System.out.println("startPage : " + startPage);
			System.out.println("endPage : " + endPage);
			System.out.println("ajax : " + ajax);
			System.out.println("keyword : " + keyword);
			System.out.println("==============================");

			request.setAttribute("noticeList", noticeList);
			request.setAttribute("currentPage", page);
			request.setAttribute("maxPage", maxPage);
			request.setAttribute("startPage", startPage);
			request.setAttribute("endPage", endPage);
			request.setAttribute("totalListCnt", totalListCnt);
			request.setAttribute("keyword", keyword);

			if ("true".equals(ajax)) {
				response.setContentType("text/html;charset=UTF-8");
				request.getRequestDispatcher("/WEB-INF/delivery/notice/notice_list_ajax.jsp").forward(request,
						response);
				return;
			}

			request.getRequestDispatcher("/WEB-INF/delivery/notice/notice_list.jsp").forward(request, response);
			return;
		}

		// 공지사항 등록 페이지
		else if ("/notice_create".equals(path)) {
			request.getRequestDispatcher("/WEB-INF/delivery/notice/notice_create.jsp").forward(request, response);
			return;
		}

		// 공지사항 상세 페이지
		else if ("/notice_detail".equals(path)) {
			String nidParam = request.getParameter("nid");

			if (nidParam == null || nidParam.isBlank()) {
				response.sendRedirect(contextPath + "/notice/notice_list");
				return;
			}

			int nid;

			try {
				nid = Integer.parseInt(nidParam);
			} catch (NumberFormatException e) {
				response.sendRedirect(contextPath + "/notice/notice_list");
				return;
			}

			NoticeDTO notice = noticeService.getNotice(nid);

			if (notice == null) {
				response.sendRedirect(contextPath + "/notice/notice_list");
				return;
			}

			request.setAttribute("notice", notice);
			request.getRequestDispatcher("/WEB-INF/delivery/notice/notice_detail.jsp").forward(request, response);
			return;
		}

		// 공지사항 수정 페이지
		else if ("/notice_update".equals(path)) {
			String nidParam = request.getParameter("nid");

			if (nidParam == null || nidParam.isBlank()) {
				response.sendRedirect(contextPath + "/notice/notice_list");
				return;
			}

			int nid;

			try {
				nid = Integer.parseInt(nidParam);
			} catch (NumberFormatException e) {
				response.sendRedirect(contextPath + "/notice/notice_list");
				return;
			}

			NoticeDTO notice = noticeService.getNotice(nid);

			if (notice == null) {
				response.sendRedirect(contextPath + "/notice/notice_list");
				return;
			}

			request.setAttribute("notice", notice);
			request.getRequestDispatcher("/WEB-INF/delivery/notice/notice_update.jsp").forward(request, response);
			return;
		}

		// 공지사항 삭제
		else if ("/notice_delete".equals(path)) {
			String nidParam = request.getParameter("nid");

			if (nidParam == null || nidParam.isBlank()) {
				response.sendRedirect(contextPath + "/notice/notice_list");
				return;
			}

			int nid;

			try {
				nid = Integer.parseInt(nidParam);
			} catch (NumberFormatException e) {
				response.sendRedirect(contextPath + "/notice/notice_list");
				return;
			}

			int result = noticeService.deleteNotice(nid);

			System.out.println("공지사항 삭제 결과 : " + result);

			response.sendRedirect(contextPath + "/notice/notice_list");
			return;
		}

		response.sendRedirect(contextPath + "/notice/notice_list");
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		response.setCharacterEncoding("UTF-8");

		String path = request.getPathInfo();
		String contextPath = request.getContextPath();

		System.out.println("POST 요청 : " + path);

		// 공지사항 등록
		if ("/notice_create".equals(path)) {
			String title = request.getParameter("title");
			String content = request.getParameter("content");
			String admin = request.getParameter("admin");
			String important = request.getParameter("important");

			if (important == null) {
				important = "N";
			}

			NoticeDTO notice = new NoticeDTO();

			notice.setTitle(title);
			notice.setContent(content);
			notice.setAdmin(admin);
			notice.setImportant(important);

			int result = noticeService.createNotice(notice);

			if (result > 0) {
				response.sendRedirect(contextPath + "/notice/notice_list");
			} else {
				response.sendRedirect(contextPath + "/notice/notice_create");
			}
			return;
		}

		// 공지사항 수정
		else if ("/notice_update".equals(path)) {
			int nid = Integer.parseInt(request.getParameter("nid"));

			String title = request.getParameter("title");
			String content = request.getParameter("content");
			String important = request.getParameter("important");

			if (important == null) {
				important = "N";
			}

			NoticeDTO notice = new NoticeDTO();

			notice.setNid(nid);
			notice.setTitle(title);
			notice.setContent(content);
			notice.setImportant(important);

			int result = noticeService.updateNotice(notice);

			System.out.println("공지사항 수정 결과 : " + result);

			response.sendRedirect(contextPath + "/notice/notice_detail?nid=" + nid);
			return;
		}

		response.sendRedirect(contextPath + "/notice/notice_list");
	}
}