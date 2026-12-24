package com.delivery;

import java.util.List;

import com.spot.SpotService;

import jakarta.servlet.http.HttpServletRequest;

public class DeliveryDetailController implements DeliveryInterface {

	@Override
	public String execute(DeliveryDTO dto, DeliveryHistoryDTO vo , HttpServletRequest request) {
	
		DeliverySVC svc = new DeliverySVC(request.getServletContext());
		SpotService spotSVC = new SpotService(request.getServletContext());
		DeliveryDTO delivery = svc.getDelivery(dto);

		List<DeliveryHistoryDTO> historyList = svc.getDeliveryHistory(vo);

		// 상세 보기 페이지에서 EL로 끌어오기 위해 request에 담기
		request.setAttribute("delivery", delivery);
		request.setAttribute("historyList", historyList);
		request.setAttribute("spotList", spotSVC.getSpotListCode());
		
		// 배송 상세 정보가 존재하지 않으면 접근이 되지 않도록
		String moveUrl = "/delivery/deliveryList";
		
		if(delivery.getTr_num() != 0) {
			moveUrl="/delivery/deliveryDetail";			
		}
		
		return moveUrl;
	}

}
