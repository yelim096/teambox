package com.delivery;

import jakarta.servlet.http.HttpServletRequest;

public class DeliveryDeleteController implements DeliveryInterface {

	@Override
	public String execute(DeliveryDTO dto, DeliveryHistoryDTO vo, HttpServletRequest request) {
		DeliverySVC svc = new DeliverySVC(request.getServletContext());
		int cnt = svc.deliveryDelete(dto);

		String moveUrl="/delivery/deliveryDetail/";	
		
		// 배송 상세보기 삭제 완료시 리스트 페이지로 돌아가도록
		if(cnt > 0) {
			moveUrl="/delivery/deliveryList";
		}
		
		return moveUrl;
	}

}
