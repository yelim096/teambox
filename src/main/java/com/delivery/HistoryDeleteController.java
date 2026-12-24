package com.delivery;

import jakarta.servlet.http.HttpServletRequest;

public class HistoryDeleteController implements DeliveryInterface {

	@Override
	public String execute(DeliveryDTO dto, DeliveryHistoryDTO vo, HttpServletRequest request) {
		DeliverySVC svc = new DeliverySVC(request.getServletContext());
		String lastYN = request.getParameter("lastYN");
		String lastStatus = request.getParameter("lastStatus");
		int did = Integer.parseInt( request.getParameter("did"));
		int cnt = svc.historyDelete(vo, lastYN, lastStatus, did);

		// 배송 이력 부분삭제 비동기화로 처리 
		String moveUrl="json:error";	
		
		if(cnt > 0) {
			moveUrl="json:success";
		}
		
		return moveUrl;
	}

}
