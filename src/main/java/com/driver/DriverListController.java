package com.driver;

import java.io.IOException;
import java.util.ArrayList;

import com.delivery.PageInfo;
import com.spot.SpotService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

public class DriverListController implements DriverInterface {

	@Override
	public String execute(HttpServletRequest request, DriverDTO dto) throws ServletException, IOException {

		DriverService svc = new DriverService(request.getServletContext());
		SpotService spotSvc = new SpotService(request.getServletContext());
		String path = request.getServletPath();

		 // 배송기사 목록
		if (path.equals("/driver/list.driver")) {

			int page = 1;
			String pageParam = request.getParameter("page");
			if (pageParam != null && !pageParam.equals("")) {
				try {
					page = Integer.parseInt(pageParam);
				} catch (NumberFormatException e) {
					page = 1;
				}
			}
			if (page < 1) {
				page = 1;
			}

			// 검색어
			String keyword = request.getParameter("keyword");
			if (keyword == null) {
				keyword = "";
			}

			// 기사 상태
			String status = request.getParameter("status");

			if (status == null) {
				status = "";
			}

			// 한 페이지 기사 수
			int limit = 8;

			// 전체 기사 수
			int listCount = svc.getDriverListCount(keyword, status);

			// 최대 페이지
			int maxPage = 0;
			if (listCount % limit == 0) {
				maxPage = listCount / limit;
			} else {
				maxPage = listCount / limit + 1;
			}

			// 존재하지 않는 페이지 접근 방지
			if (maxPage > 0 && page > maxPage) {
				page = maxPage;
			}

			// 페이지 버튼 개수
			int pageBlock = 5;

			// 시작 페이지
			int startPage = ((page - 1) / pageBlock) * pageBlock + 1;

			// 마지막 페이지
			int endPage = startPage + pageBlock - 1;
			if (endPage > maxPage) {
				endPage = maxPage;
			}

			// 검색 결과가 없는 경우
			if (maxPage == 0) {
				startPage = 1;
				endPage = 0;
			}

			// PageInfo
			PageInfo pageInfo = new PageInfo();

			pageInfo.setPage(page);
			pageInfo.setMaxPage(maxPage);
			pageInfo.setStartPage(startPage);
			pageInfo.setEndPage(endPage);
			pageInfo.setListCount(listCount);

			// 배송기사 목록 조회
			ArrayList<DriverDTO> driverList = svc.driverList(page, limit, keyword, status);

			// JSP 전달
			request.setAttribute("pageInfo", pageInfo);
			request.setAttribute("driverList", driverList);
			request.setAttribute("keyword", keyword);
			request.setAttribute("status", status);
			request.setAttribute("listCount", listCount);
			return "/delivery/driverList";
		}

		 // 배송기사 등록
		else if (path.equals("/driver/create.driver")) {

			// 처음 등록 화면에 들어온 경우
			if (dto.getLogin_id() == null || dto.getLogin_id().equals("")) {
				request.setAttribute("nextDriverNo", svc.nextDriverNo());
				request.setAttribute("spotList", spotSvc.getSpotListCode());
				return "/delivery/driverCreate";
			}

			//아이디 중복 확인 후 등록
			if (svc.checkLoginId(dto.getLogin_id())) {
				request.setAttribute("driver", dto);
				request.setAttribute("nextDriverNo", svc.nextDriverNo()); 
				request.setAttribute("spotList", spotSvc.getSpotListCode());
				request.setAttribute("msg", "이미 사용 중인 아이디입니다.");
				return "/delivery/driverCreate";
			}

			int result = svc.driverInsert(dto);
			if (result > 0) {
				return "/driver/list.driver";
			}

			// 등록 실패
			request.setAttribute("driver", dto);
			request.setAttribute("spotList", spotSvc.getSpotListCode());
			request.setAttribute("msg", "배송기사 등록에 실패했습니다.");
			return "/delivery/driverCreate";
		}

		else if (path.equals("/driver/idDoubldChk.driver")) {
			String loginId = dto.getLogin_id();

			if (loginId == null || loginId.trim().equals("")) {
				return "json:{\"duplicate\":false,\"msg\":\"아이디를 입력해주세요.\"}";
			}

			boolean duplicate = svc.checkLoginId(loginId.trim());
			if (duplicate) {
				return "json:{\"duplicate\":true,\"msg\":\"이미 사용 중인 아이디입니다.\"}";
			}

			return "json:{\"duplicate\":false,\"msg\":\"사용 가능한 아이디입니다.\"}";
		}

		//배송기사 수정
		else if (path.equals("/driver/update.driver")) {
			// GET화면 수정
			if (request.getMethod().equalsIgnoreCase("GET")) {

				String driverNo = request.getParameter("driver_no");

				if (driverNo == null || driverNo.equals("")) {

					return "/driver/list.driver";
				}

				try {

					int no = Integer.parseInt(driverNo);

					DriverDTO driver = svc.selectDriver(no);

					if (driver == null) {

						return "/driver/list.driver";
					}

					request.setAttribute("driver", driver);

				} catch (NumberFormatException e) {

					return "/driver/list.driver";
				}

				request.setAttribute("spotList", spotSvc.getSpotListCode());

				return "/delivery/driverUpdate";
			}
			
			// 수정할 기사 번호 확인
			if (dto.getDriver_no() == 0) {

				String driverNo = request.getParameter("driver_no");

				if (driverNo == null || driverNo.equals("")) {

					return "/driver/list.driver";
				}

				try {

					dto.setDriver_no(Integer.parseInt(driverNo));

				} catch (NumberFormatException e) {

					return "/driver/list.driver";
				}
			}

			
			 //기존 기사 정보 조회
			 //login_id가 POST에서 넘어오지 않는 경우 DB에 있는 기존 login_id를 사용한다.
			 
			DriverDTO oldDriver = svc.selectDriver(dto.getDriver_no());

			if (oldDriver == null) {

				return "/driver/list.driver";
			}

			
			// login_id가 비어 있으면 기존 login_id 사용
			 
			if (dto.getLogin_id() == null || dto.getLogin_id().trim().equals("")) {

				dto.setLogin_id(oldDriver.getLogin_id());
			}

			
			 // 기사명도 비어 있으면 기존 값 사용
			if (dto.getDriver_nm() == null || dto.getDriver_nm().trim().equals("")) {

				dto.setDriver_nm(oldDriver.getDriver_nm());
			}

			/*
			 * 전화번호도 비어 있으면 기존 값 사용
			 */
			if (dto.getDriver_tel() == null || dto.getDriver_tel().trim().equals("")) {

				dto.setDriver_tel(oldDriver.getDriver_tel());
			}

			if (dto.getSpot_code() == null || dto.getSpot_code().trim().equals("")) {

				dto.setSpot_code(oldDriver.getSpot_code());
			}

			if (dto.getDriver_status() == null || dto.getDriver_status().trim().equals("")) {

				dto.setDriver_status(oldDriver.getDriver_status());
			}

			boolean changePassword = dto.getPassword() != null && !dto.getPassword().trim().equals("");


			int result = svc.driverUpdate(dto, changePassword);

			if (result > 0) {

				return "/driver/list.driver";
			}

			// 수정 실패
			request.setAttribute("driver", dto);

			request.setAttribute("spotList", spotSvc.getSpotListCode());

			request.setAttribute("msg", "배송기사 수정에 실패했습니다.");

			return "/delivery/driverUpdate";
		}

		
		 // 배송기사 삭제
		else if (path.equals("/driver/delete.driver")) {

			String[] driverNos = request.getParameterValues("driver_no");

			
			// 선택된 기사가 없는 경우
			if (driverNos == null || driverNos.length == 0) {

				return "/driver/list.driver";

			}

			
			 //선택한 기사 삭제
			for (String driverNo : driverNos) {

				try {

					int no = Integer.parseInt(driverNo);

					svc.driverDelete(no);

				} catch (NumberFormatException e) {

					e.printStackTrace();
				}

			}

			// 삭제 후 목록으로 이동 여기서 list.driver로 다시 요청해야 driverList가 정상적으로 조회됨

			return "/driver/list.driver";
		}
		return "/delivery/driverList";
	}

}