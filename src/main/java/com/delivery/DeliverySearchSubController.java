package com.delivery;

import java.util.ArrayList;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;

public class DeliverySearchSubController implements DeliveryInterface {

	@Override
    public String execute(DeliveryDTO dto, DeliveryHistoryDTO vo, HttpServletRequest request) {
        ServletContext context = request.getServletContext();
        DeliverySVC svc = new DeliverySVC(context);

        // 1. 파라미터 수신 (검색어 및 페이지 번호)
        String keyword = request.getParameter("keyword");
        String pageParam = request.getParameter("page");

        int page = 1; // 기본 페이지
        int limit = 10; // 한 페이지에 보여줄 게시물 수

        if (pageParam != null && !pageParam.trim().isEmpty()) {
            try {
                page = Integer.parseInt(pageParam);
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        // 2. 검색어에 따른 목록 조회 및 전체 건수 계산
        ArrayList<DeliveryDTO> deliveryList = null;
        int listCount = 0;

        if (keyword != null && !keyword.trim().isEmpty()) {
            // 검색어가 존재하는 경우 (운송장번호 검색)
            listCount = svc.getSearchListCount(keyword.trim());
            deliveryList = svc.getSearchDeliveryList(keyword.trim(), page, limit);
        } else {
            // 검색어가 없는 경우 전체 목록 조회
            listCount = svc.getListCount();
            deliveryList = svc.deliveryList(page, limit);
        }

        // 3. 페이지네이션 연산
        int maxPage = (int) ((double) listCount / limit + 0.95); // 총 페이지 수
        int startPage = (((int) ((double) page / 10 + 0.9)) - 1) * 10 + 1; // 시작 페이지 번호
        int endPage = startPage + 10 - 1; // 끝 페이지 번호

        if (endPage > maxPage) {
            endPage = maxPage;
        }

        PageInfo pageInfo = new PageInfo();
        pageInfo.setPage(page);
        pageInfo.setMaxPage(maxPage);
        pageInfo.setStartPage(startPage);
        pageInfo.setEndPage(endPage);
        pageInfo.setListCount(listCount);

        // 4. request 객체에 데이터 저장
        request.setAttribute("deliveryList", deliveryList);
        request.setAttribute("pageInfo", pageInfo);

        // 5. 이동할 JSP 경로 반환
        return "/delivery/deliveryList";
    }
}