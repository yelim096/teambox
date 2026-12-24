package com.spot;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletContext;

public class SpotService {

	private SpotDAO spotDAO;

	public SpotService(ServletContext context) {
		spotDAO = new SpotDAO(context);
	}

	public int createSpot(SpotDTO spot) {
		return spotDAO.createSpot(spot);
	}

	public List<SpotDTO> getSpotList() {
		return spotDAO.getSpotList();
	}

	public SpotDTO getSpot(int sid) {
		return spotDAO.getSpot(sid);
	}

	public int updateSpot(SpotDTO spot) {
		return spotDAO.updateSpot(spot);
	}

	public int deleteSpot(int sid) {
		return spotDAO.deleteSpot(sid);
	}

	// 전체 지점 개수
	public int getListCount() {
		return spotDAO.getListCount();
	}

	// 전체 지점 페이징
	public ArrayList<SpotDTO> spotList(int page, int limit) {
		return spotDAO.spotList(page, limit);
	}

	// 상태별 지점 개수
	public int getListCount(String status) {
		return spotDAO.getListCount(status);
	}

	// 상태별 지점 페이징
	public ArrayList<SpotDTO> spotList(int page, int limit, String status) {
		return spotDAO.spotList(page, limit, status);
	}

	// 검색 지점 개수
	public int getSearchListCount(String keyword) {
		return spotDAO.getSearchListCount(keyword);
	}

	// 검색 지점 페이징
	public ArrayList<SpotDTO> searchSpotList(int page, int limit, String keyword) {
		return spotDAO.searchSpotList(page, limit, keyword);
	}

	// 상태 + 검색 지점 개수
	public int getStatusSearchListCount(String status, String keyword) {
		return spotDAO.getStatusSearchListCount(status, keyword);
	}

	// 상태 + 검색 지점 페이징
	public ArrayList<SpotDTO> statusSearchSpotList(int page, int limit, String status, String keyword) {
		return spotDAO.statusSearchSpotList(page, limit, status, keyword);
	}

	// 기사 등록/수정 화면에서 사용할 활성 지점 목록
	public List<SpotDTO> getSpotListCode() {
		return spotDAO.getSpotListCode();
	}
}