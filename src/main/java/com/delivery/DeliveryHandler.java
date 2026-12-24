package com.delivery;

import java.util.HashMap;

public class DeliveryHandler {
	private HashMap<String, DeliveryInterface> handler = new HashMap<>();
	{

		// 관리자로그인
		handler.put("/AdminLogin.delivery", new AdminLoginController());
		
		//
		handler.put("/delivery_Index.delivery", new DeliveryIndexController());
		
		// 배송 상세보기
		handler.put("/delivery_detail.delivery", new DeliveryDetailController());

		// 배송 정보 업데이트
		handler.put("/delivery_update.delivery", new DeliveryUpdateController());

		// 배송 이력 수정
		handler.put("/history_update.delivery", new HistoryUpdateController());

		// 배송 정보 삭제
		handler.put("/delivery_delete.delivery", new DeliveryDeleteController());

		// 배송 이력 삭제
		handler.put("/history_delete.delivery", new HistoryDeleteController());

		// 배송 이력 등록
		handler.put("/history_insert.delivery", new HistoryInsertController());
		
		// 배송목록 보기
		handler.put("/DeliveryList.delivery", new DeliveryListSubController());
				
		// 배송 등록
		handler.put("/DeliveryCreate.delivery", new DeliveryCreateSubController());
		
		// 담당자 ID 목록 가져오기
		handler.put("/DeliveryMGRList.delivery", new DeliveryMGRListSubController());
		
		// 배송 목록 검색
		handler.put("/DeliverySearch.delivery", new DeliverySearchSubController());



	}

	public HashMap<String, DeliveryInterface> getHandler() {
		return handler;
	}

	
}
