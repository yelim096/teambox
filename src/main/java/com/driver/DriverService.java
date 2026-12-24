package com.driver;

import java.util.ArrayList;
import java.util.List;

import org.json.simple.JSONArray;

import jakarta.servlet.ServletContext;

public class DriverService {

    DriverDAO dao = null;
	
	public DriverService() { this.dao = new DriverDAO(); }
	public DriverService(ServletContext context) {
		if(context != null) this.dao = new DriverDAO(context);
		else this.dao = new DriverDAO();
	}
    
    // 배송기사 로그인
 	public DriverListDTO login(String id, String pw) {
 		return dao.login(id, pw);
 	}

    public DriverDTO loginCheck(String loginId, String password) {
        return dao.loginCheck(loginId, password);
    }

    public List<DriverDTO> getTodayDeliveries(String driverId, String status, int startRow, int pageSize) {
        return dao.getTodayDeliveries(driverId, status, startRow, pageSize);
    }

    public int getCount(String driverId, String status) {
        return dao.getDeliveryCountByStatus(driverId, status);
    }

    public DriverDTO getDetail(String trackingNo) {
        return dao.getDetail(trackingNo);
    }

    public int updateStatus(String trackingNo, String status, String login_id) {
        return dao.updateStatus(trackingNo, status, login_id);
    }
    
    public int nextDriverNo() {
        return dao.nextDriverNo();
    }

    public int driverInsert(DriverDTO dto) {
        return dao.driverInsert(dto);
    }

    // 배송기사 목록 - 검색
    public ArrayList<DriverDTO> driverList(
            int page,
            int limit,
            String keyword,
            String status) {

        return dao.driverList(page, limit, keyword, status);
    }

    // 기존 코드 호환용
    public ArrayList<DriverDTO> driverList(int page, int limit) {
        return dao.driverList(page, limit);
    }

    public DriverDTO selectDriver(int driverNo) {
        return dao.selectDriver(driverNo);
    }

    // 검색 조건을 적용한 전체 기사 수
    public int getDriverListCount(String keyword, String status) {
        return dao.driverListCount(keyword, status);
    }

    // 기존 코드 호환용
    public int getDriverListCount() {
        return dao.getDriverListCount();
    }

    public int driverUpdate(DriverDTO dto, boolean changePassword) {
        return dao.driverUpdate(dto, changePassword);
    }

    public int driverUpdateImage(DriverDTO dto) {
        return dao.driverUpdateImage(dto);
    }
    
    // 배송기사 삭제
    public int driverDelete(int driverNo) {
        return dao.driverDelete(driverNo);

    }
    
    //아이디 중복 값 체크 
    public boolean checkLoginId(String loginId) {
        return dao.checkLoginId(loginId);
    }
    
    public int driverTotalCount() {
        return dao.driverTotalCount();
    }
    
    
    //
    public String selectOneDriverImage(int driverNo) {
    	return dao.selectOneDriverImage(driverNo);
    }
    
 // 지점별 배송기사 데이터 가져오기
   	public JSONArray spotDriverList(String spot_code){
   		return dao.spotDriverList(spot_code);
   	}

}