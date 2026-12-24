package com.delivery;

import java.util.ArrayList;

import jakarta.servlet.http.HttpServletRequest;

public class DeliveryListSubController implements DeliveryInterface {

	@Override
	public String execute(DeliveryDTO dto, DeliveryHistoryDTO vo, HttpServletRequest request) {
		
		int page=1;  //현재 선택한 페이지를 받을 변수(nowBtn에 해당됨)
		int limit=10; //한 페이지에 보여줄 목록 개수 (onePageListCnt에 해당됨)

		if( !(request.getParameter("page")==null || request.getParameter("page").equals("")) ) 
			page=Integer.parseInt(request.getParameter("page"));

		DeliverySVC svc = new DeliverySVC(request.getServletContext());
		int listCount=svc.getListCount(); 

		int maxPage;
		if(listCount%limit==0) maxPage = listCount/limit;
		else  maxPage = listCount/limit+1 ;

		//현재 페이지에서 보여줄 시작 페이지번호(시작 버튼 버튼번호)_수정
		int startPage = (((int) (  (double)page / limit + 0.9)  ) - 1) * limit + 1;
		//현재 페이지에 보여줄 마지막 페이지 번호(마지막 버튼 버튼번호)_수정
		int endPage = startPage+limit-1;

		if (endPage> maxPage) endPage= maxPage;

		PageInfo pageInfo = new PageInfo();
		pageInfo.setEndPage(endPage);
		pageInfo.setListCount(listCount);
		pageInfo.setMaxPage(maxPage);
		pageInfo.setPage(page);
		pageInfo.setStartPage(startPage);	
		request.setAttribute("pageInfo", pageInfo);
		
		/*페이징 끝*/
		
		ArrayList<DeliveryDTO> deliveryList = svc.deliveryList(page,limit);
		request.setAttribute("deliveryList", deliveryList);
		return "/delivery/deliveryList";
	}

}