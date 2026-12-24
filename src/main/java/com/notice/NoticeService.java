package com.notice;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletContext;

public class NoticeService {

	private NoticeDAO dao;

	public NoticeService(ServletContext context) {
		dao = new NoticeDAO(context);
	}

	// 공지사항 등록
	public int createNotice(NoticeDTO notice) {
		return dao.createNotice(notice);
	}

	// 공지사항 목록 조회
	public List<NoticeDTO> getNoticeList() {
		return dao.getNoticeList();
	}

	// 공지사항 수정
	public int updateNotice(NoticeDTO notice) {
		return dao.updateNotice(notice);
	}

	// 공지사항 삭제
	public int deleteNotice(int nid) {
		return dao.deleteNotice(nid);
	}

	// 공지사항 상세 조회
	public NoticeDTO getNotice(int nid) {
		return dao.getNotice(nid);
	}

	// 전체 공지사항 개수
	public int getListCount() {
		return dao.getListCount();
	}

	// 페이징된 공지사항 목록
	public ArrayList<NoticeDTO> noticeList(int page, int limit) {
		return dao.noticeList(page, limit);
	}

	// 검색된 공지사항 개수
	public int getSearchListCount(String keyword) {
		return dao.getSearchListCount(keyword);
	}

	// 검색된 공지사항 페이징
	public ArrayList<NoticeDTO> searchNoticeList(int page, int limit, String keyword) {
		return dao.searchNoticeList(page, limit, keyword);
	}
	// 기사페이지에 최신공지 3개
	public List<NoticeDTO> dashboardNoticeList() {
		return dao.dashboardNoticeList();
	}
}