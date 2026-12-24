package com.driver;

import java.io.IOException;
import java.util.Arrays;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

//배송상태 변경
public class DeliveryOneDriverUpdateStatusController implements DriverInterface {

	@Override
	public String execute(HttpServletRequest request, DriverDTO dto) throws ServletException, IOException {
		String trackingNo = request.getParameter("trackingNo");
        String status = request.getParameter("status");
        String old_status = request.getParameter("old_status");
        String moveURL = null;
        
        //배송상태 업데이트에 필요
    	String[] deliveryStatusArr = {"상품준비중", "배송준비중", "배송중", "배송완료"};
        int new_idx = Arrays.asList(deliveryStatusArr).indexOf(status);
        int old_idx = Arrays.asList(deliveryStatusArr).indexOf(old_status);
        if( new_idx > old_idx ) {
        	DriverService driverService = new DriverService(request.getServletContext()); 
        	
        	HttpSession session = request.getSession();
        	int cnt = driverService.updateStatus(trackingNo, status, (String) session.getAttribute("loginID"));
        	request.setAttribute("cnt",cnt);
        	moveURL = "/DeliveryOneDriverList.driver";
        }
        
        return moveURL;
	}

}
