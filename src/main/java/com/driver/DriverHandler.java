package com.driver;

import java.util.HashMap;

import com.delivery.DeliveryOneDriverDetailSubController;
import com.delivery.DeliveryOneDriverListSubController;

public class DriverHandler {

	private HashMap<String, DriverInterface> handler = new HashMap<>();

	{
		// 배송기사 로그인
		handler.put("/driver_login.driver", new DriverLoginController());

		// 관리자 배송기사 관리
		handler.put("/driver/list.driver", new DriverListController());
		handler.put("/driver/create.driver", new DriverListController());
		handler.put("/driver/update.driver", new DriverListController());
		handler.put("/driver/delete.driver", new DriverListController());
		handler.put("/driver/idDoubldChk.driver", new DriverListController());
		handler.put("/driver/myinfo.driver", new DriverMyInfoController());

		// 배송기사 메인
		handler.put("/driver/index.driver", new DriverIndexController());

		// 배송기사 내 정보
		handler.put("/driver/myinfo.driver", new DriverMyInfoController());

		// 배송기사 한 명 당 배송목록
		handler.put("/DeliveryOneDriverList.driver", new DeliveryOneDriverListSubController());

		// 배송기사 배송 상세
		handler.put("/DeliveryOneDriverDetail.driver", new DeliveryOneDriverDetailSubController());
	
     	//배송기사 한명의 배송상태 변경하기
     	handler.put("/DeliveryOneDriverUpdateStatus.driver", new DeliveryOneDriverUpdateStatusController());
     	
     	//지점별 기사 목록 가져오기
     	handler.put("/driver/spotDriverList.driver", new SpotDriverListController());
		
	}


	public HashMap<String, DriverInterface> getHandler() {
		return handler;
	}

	public DriverInterface get(String path) {
		return handler.get(path);
	}
}