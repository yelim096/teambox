package com.delivery;

import jakarta.servlet.http.HttpServletRequest;

public class HistoryUpdateController implements DeliveryInterface {

	@Override
	public String execute(DeliveryDTO dto, DeliveryHistoryDTO vo, HttpServletRequest request) {
		System.out.println("vo: "+vo);
		DeliverySVC svc = new DeliverySVC(request.getServletContext());
		int cnt = svc.historyUpdate(vo);

		// 배송 상세 정보 업데이트 비동기화로 처리 
		String moveUrl="json:error";	
		
		if(cnt > 0) {
			moveUrl="json:success";
		}
		
		return moveUrl;
	}

}
