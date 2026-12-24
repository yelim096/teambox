package com.delivery;

import java.util.List;

import com.driver.DriverService;
import com.spot.SpotService;

import jakarta.servlet.http.HttpServletRequest;

public class DeliveryIndexController implements DeliveryInterface {

    @Override
    public String execute(
            DeliveryDTO dto,
            DeliveryHistoryDTO vo,
            HttpServletRequest request) {


        // 배송 서비스
        
        DeliverySVC deliverySvc = new DeliverySVC(request.getServletContext());

        // 배송 준비
        int deliveryReady = deliverySvc.getStatusCount("배송준비중");


        // 배송 중
        int deliveryIng = deliverySvc.getStatusCount("배송중");


        // 배송 완료
        int deliveryComplete = deliverySvc.getStatusCount("배송완료");
        
        // 최근 배송 이력
     	List<DeliveryHistoryDTO> recentHistory = deliverySvc.getRecentHistory();
     
     	// 지점별 배송 현황
     	List<DeliveryHistoryDTO> branchDeliveryStatus = deliverySvc.getBranchDeliveryStatus();

       
        // 배송기사
        DriverService driverService = new DriverService(request.getServletContext());

        int driverTotal = driverService.getDriverListCount();


        
        // 지점
        SpotService spotService = new SpotService(request.getServletContext());

        int spotTotal = spotService.getListCount();


    	// JSP로 전달
		request.setAttribute("deliveryReady", deliveryReady);
		request.setAttribute("deliveryIng", deliveryIng);
		request.setAttribute("deliveryComplete", deliveryComplete);
		request.setAttribute("recentHistory", recentHistory);
		request.setAttribute("spotTotal", spotTotal);
		request.setAttribute("driverTotal", driverTotal);
		
		// 지점별 배송 현황
		request.setAttribute("branchDeliveryStatus", branchDeliveryStatus);



        return "/delivery/index";
    }
}