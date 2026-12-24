package com.delivery;

import java.util.ArrayList;
import java.util.List;

import org.json.simple.JSONArray;

import com.driver.DriverDTO;

import jakarta.servlet.ServletContext;

public class DeliverySVC {
	
	DeliveryDAO dao = null;
	
	public DeliverySVC() {}
	public DeliverySVC(ServletContext context) {
		if(context != null) this.dao = new DeliveryDAO(context);
		else this.dao = new DeliveryDAO();
	}
	
	// 배송 상세 정보 가져오기
	public DeliveryDTO getDelivery(DeliveryDTO dto) {
		return dao.getDelivery(dto);
	}
	
	// 배송 이력 가져오기
	public List<DeliveryHistoryDTO> getDeliveryHistory(DeliveryHistoryDTO vo) {
		return  dao.getDeliveryHistory(vo);
	}
	
	// 배송 정보 업데이트
	public int deliveryUpdate(DeliveryDTO dto) {
		return dao.deliveryUpdate(dto);
	}
	
	// 배송 이력 업데이트
	public int historyUpdate(DeliveryHistoryDTO vo) {
		return dao.historyUpdate(vo);
	}
	
	// 배송 정보 삭제
	public int deliveryDelete(DeliveryDTO dto) {
		return dao.deliveryDelete(dto);
	}
	
	// 배송 이력 삭제
	public int historyDelete(DeliveryHistoryDTO vo, String lastYN, String lastStatus, int did) {
		return dao.historyDelete(vo, lastYN, lastStatus, did);
	}
	
	// 배송 이력 등록
	public int historyInsert(DeliveryHistoryDTO vo) {
		return dao.historyInsert(vo);
	}
	
	// 관리자 로그인
	public AdminDTO ad_login(String login_id, String password) {
		return dao.ad_login(login_id, password);
	}
	
	//배송 등록
	public int create(DeliveryDTO dto) {
		return dao.create(dto);
	}

	//리스트 수 가져오기
	public int getListCount() {
			return dao.getListCount();
	}
	//배송목록 보기
	public ArrayList<DeliveryDTO> deliveryList(int page, int limit) {
			return dao.deliveryList(page,limit);
	}
	// 배송 상태별 개수
	public int getStatusCount(String status) {
	    return dao.getStatusCount(status);
	}
	public JSONArray mgrList() {
		return dao.mgrList();
	}
	
	// 최근 배송 이력
	public List<DeliveryHistoryDTO> getRecentHistory() {
	    return dao.getRecentHistory();

	}
	
	// 지점별 배송 현황
	public List<DeliveryHistoryDTO> getBranchDeliveryStatus() {
		return dao.getBranchDeliveryStatus();

	}
	
	//배송기사 한 명의 배송목록리스트
	public List<ArrayList<Object>> getTodayDeliveries(String driverId, int startRow, int pageSize, String statuses) {
		return dao.getTodayDeliveries(driverId, startRow, pageSize, statuses);
	} 
	
	//배송기사 1명의 배송목록 1개의 상세보기
    public  ArrayList<Object> getDetail(String loginId, String tr_num) {
        return dao.getDetail(loginId, tr_num);
    }
    
    // 검색 리스트 수
	public int getSearchListCount(String trim) {
		return dao.getSearchListCount(trim);
	}
	
	// 배송 검색 리스트 수
	public ArrayList<DeliveryDTO> getSearchDeliveryList(String trim, int page, int limit) {
		return dao.getSearchDeliveryList(trim, page, limit);
	}
}

