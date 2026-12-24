package com.delivery;

import jakarta.servlet.http.HttpServletRequest;

public class HistoryInsertController implements DeliveryInterface {

	@Override
	public String execute(DeliveryDTO dto, DeliveryHistoryDTO vo, HttpServletRequest request) {
		DeliverySVC svc = new DeliverySVC(request.getServletContext());
		int cnt = svc.historyInsert(vo);

		// 배송 상세 정보 업데이트 비동기 방식으로 처리
		String moveUrl="json:error";	
		
		if(cnt > 0) {
			moveUrl="json:success";
		}
		
		return moveUrl;
	}

}
