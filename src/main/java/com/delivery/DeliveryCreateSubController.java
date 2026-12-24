package com.delivery;

import java.util.ArrayList;
import java.util.Enumeration;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;

public class DeliveryCreateSubController implements DeliveryInterface {

	@Override
	public String execute(DeliveryDTO dto, DeliveryHistoryDTO vo, HttpServletRequest request) {
		String returnUrl = "/delivery/deliveryCreate";
		String method = request.getMethod(); // "POST"
		
		int page=1;  //현재 선택한 페이지를 받을 변수(nowBtn에 해당됨)
		int limit=5; //한 페이지에 보여줄 목록 개수 (onePageListCnt에 해당됨)
		
		if (method.equals("POST")) {
			
			ServletContext context = request.getServletContext();
			
			Enumeration<String> names = request.getParameterNames();
			while (names.hasMoreElements()) {
				String paramName = names.nextElement();
				String paramValue = request.getParameter(paramName);
				try {
					// 로직 작성
					if(paramValue != null && !paramValue.equals("")) {
						switch(paramName) {						
						case "statuses" :  dto.setStatuses(paramValue); break;
						case "tr_num" :  dto.setTr_num(Long.parseLong(paramValue)); break;
						case "snd_nm" :  dto.setSnd_nm(paramValue); break;
						case "snd_tel" :  dto.setSnd_tel(paramValue); break;
						case "rcv_nm" :  dto.setRcv_nm(paramValue); break;
						case "rcv_tel" :  dto.setRcv_tel(paramValue); break;
						case "address" :  dto.setAddress(paramValue); break;
						case "mgr" :  dto.setMgr(paramValue); break;
						}
					}
				} catch(Exception e) {
					e.printStackTrace();
					}
				}
			DeliverySVC svc = new DeliverySVC(context);
			int result = svc.create(dto);
			if (result > 0) {
				if( !(request.getParameter("page")==null || request.getParameter("page").equals("")) ) 
					page=Integer.parseInt(request.getParameter("page"));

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
				
				ArrayList<DeliveryDTO> deliveryList = svc.deliveryList(page,limit);
				request.setAttribute("deliveryList", deliveryList);
				returnUrl = "/delivery/deliveryList";
			} else {
				request.setAttribute("errorMsg", "<p style=\"color:red;\">배송등록이 되지 않았습니다.</p>");
				returnUrl = "/delivery/deliveryCreate";			}
		}
			return returnUrl;
	}
}