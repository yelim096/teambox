package com.notice;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import com.util.DBConnection;

import jakarta.servlet.ServletContext;

public class NoticeDAO {

	private final Properties props = new Properties();

	public NoticeDAO(ServletContext context) {
		if (context == null) {
			throw new IllegalArgumentException("ServletContext가 null입니다.");
		}

		try (InputStream input = context.getResourceAsStream("/WEB-INF/sqlMapper/noticeMapper.xml")) {

			if (input == null) {
				throw new RuntimeException("noticeMapper.xml 파일을 찾을 수 없습니다.");
			}

			props.loadFromXML(input);

			System.out.println("noticeMapper.xml 로딩 성공");

		} catch (IOException e) {
			throw new RuntimeException("noticeMapper.xml 로딩 실패", e);
		}
	}

	private String getQuery(String key) {
		String sql = props.getProperty(key);

		if (sql == null) {
			throw new RuntimeException("noticeMapper.xml에 SQL key가 없습니다 : " + key);
		}

		return sql;
	}

	// 공지사항 등록
	public int createNotice(NoticeDTO notice) {
		String sql = getQuery("noticeInsert");
		int result = 0;

		try (Connection conn = DBConnection.getConnection()) {
			try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
				pstmt.setString(1, notice.getTitle());
				pstmt.setString(2, notice.getContent());
				pstmt.setString(3, notice.getAdmin());
				pstmt.setString(4, notice.getImportant());

				result = pstmt.executeUpdate();

				if (result > 0) {
					DBConnection.commit(conn);
				} else {
					DBConnection.rollback(conn);
				}
			} catch (Exception e) {
				DBConnection.rollback(conn);
				throw e;
			}
		} catch (Exception e) {
			System.out.println("NoticeDAO.createNotice() 오류");
			e.printStackTrace();
		}

		return result;
	}

	// 공지사항 목록 조회
	public List<NoticeDTO> getNoticeList() {

		String sql = getQuery("noticeList");
		List<NoticeDTO> noticeList = new ArrayList<>();

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql);
				ResultSet rs = pstmt.executeQuery()) {

			while (rs.next()) {

				NoticeDTO notice = new NoticeDTO();

				notice.setNid(rs.getInt("nid"));
				notice.setTitle(rs.getString("title"));
				notice.setContent(rs.getString("content"));
				notice.setAdmin(rs.getString("admin"));
				notice.setCreateday(rs.getString("createday"));
				notice.setImportant(rs.getString("important"));

				noticeList.add(notice);
			}

		} catch (Exception e) {
			System.out.println("NoticeDAO.getNoticeList() 오류");
			e.printStackTrace();
		}

		return noticeList;
	}

	// 검색된 공지사항 개수
	public int getSearchListCount(String keyword) {

		String sql = getQuery("noticeSearchListCount");
		int totalListCnt = 0;

		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, keyword);
			pstmt.setString(2, keyword);
			pstmt.setString(3, keyword);

			try (ResultSet rs = pstmt.executeQuery()) {

				if (rs.next()) {
					totalListCnt = rs.getInt("TOTALCNT");
				}
			}

		} catch (Exception e) {
			System.out.println("NoticeDAO.getSearchListCount() 오류");
			e.printStackTrace();
		}

		return totalListCnt;
	}

	// 검색된 공지사항 페이징 목록
	public ArrayList<NoticeDTO> searchNoticeList(int page, int limit, String keyword) {

		String sql = getQuery("noticeSearchPaging");
		ArrayList<NoticeDTO> list = new ArrayList<>();

		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, keyword);
			pstmt.setString(2, keyword);
			pstmt.setString(3, keyword);
			pstmt.setInt(4, limit);
			pstmt.setInt(5, (page - 1) * limit);

			try (ResultSet rs = pstmt.executeQuery()) {

				while (rs.next()) {

					NoticeDTO notice = new NoticeDTO();

					notice.setNid(rs.getInt("nid"));
					notice.setTitle(rs.getString("title"));
					notice.setContent(rs.getString("content"));
					notice.setAdmin(rs.getString("admin"));
					notice.setCreateday(rs.getString("createday"));
					notice.setImportant(rs.getString("important"));

					list.add(notice);
				}
			}

		} catch (Exception e) {
			System.out.println("NoticeDAO.searchNoticeList() 오류");
			e.printStackTrace();
		}

		return list;
	}

	// 공지사항 상세 조회
	public NoticeDTO getNotice(int nid) {

		String sql = getQuery("noticeDetail");
		NoticeDTO notice = null;

		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, nid);

			try (ResultSet rs = pstmt.executeQuery()) {

				if (rs.next()) {

					notice = new NoticeDTO();

					notice.setNid(rs.getInt("nid"));
					notice.setTitle(rs.getString("title"));
					notice.setContent(rs.getString("content"));
					notice.setAdmin(rs.getString("admin"));
					notice.setCreateday(rs.getString("createday"));
					notice.setImportant(rs.getString("important"));
				}
			}

		} catch (Exception e) {
			System.out.println("NoticeDAO.getNotice() 오류");
			e.printStackTrace();
		}

		return notice;
	}

	// 공지사항 수정
	public int updateNotice(NoticeDTO notice) {
		String sql = getQuery("noticeUpdate");
		int result = 0;

		try (Connection conn = DBConnection.getConnection()) {
			try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
				pstmt.setString(1, notice.getTitle());
				pstmt.setString(2, notice.getContent());
				pstmt.setString(3, notice.getImportant());
				pstmt.setInt(4, notice.getNid());

				result = pstmt.executeUpdate();

				if (result > 0) {
					DBConnection.commit(conn);
				} else {
					DBConnection.rollback(conn);
				}
			} catch (Exception e) {
				DBConnection.rollback(conn);
				throw e;
			}
		} catch (Exception e) {
			System.out.println("NoticeDAO.updateNotice() 오류");
			e.printStackTrace();
		}

		return result;
	}

	// 공지사항 삭제
	public int deleteNotice(int nid) {
		String sql = getQuery("noticeDelete");
		int result = 0;

		try (Connection conn = DBConnection.getConnection()) {
			try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
				pstmt.setInt(1, nid);

				result = pstmt.executeUpdate();

				if (result > 0) {
					DBConnection.commit(conn);
				} else {
					DBConnection.rollback(conn);
				}
			} catch (Exception e) {
				DBConnection.rollback(conn);
				throw e;
			}
		} catch (Exception e) {
			System.out.println("NoticeDAO.deleteNotice() 오류");
			e.printStackTrace();
		}

		return result;
	}

	// 전체 공지사항 개수
	public int getListCount() {

		String sql = getQuery("noticeTotalListCount");
		int totalListCnt = 0;

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql);
				ResultSet rs = pstmt.executeQuery()) {

			if (rs.next()) {
				totalListCnt = rs.getInt("TOTALCNT");
			}

		} catch (Exception e) {
			System.out.println("NoticeDAO.getListCount() 오류");
			e.printStackTrace();
		}

		return totalListCnt;
	}

	// 공지사항 페이징 목록
	public ArrayList<NoticeDTO> noticeList(int page, int limit) {

		String sql = getQuery("noticePaging");
		ArrayList<NoticeDTO> list = new ArrayList<>();

		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, limit);
			pstmt.setInt(2, (page - 1) * limit);

			try (ResultSet rs = pstmt.executeQuery()) {

				while (rs.next()) {

					NoticeDTO notice = new NoticeDTO();

					notice.setNid(rs.getInt("nid"));
					notice.setTitle(rs.getString("title"));
					notice.setContent(rs.getString("content"));
					notice.setAdmin(rs.getString("admin"));
					notice.setCreateday(rs.getString("createday"));
					notice.setImportant(rs.getString("important"));

					list.add(notice);
				}
			}

		} catch (Exception e) {
			System.out.println("NoticeDAO.noticeList() 오류");
			e.printStackTrace();
		}

		return list;
	}

	// 배송기사 대시보드 최신 공지사항 3개
	public ArrayList<NoticeDTO> dashboardNoticeList() {

		String sql = getQuery("dashboardNoticeList");
		ArrayList<NoticeDTO> list = new ArrayList<>();

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql);
				ResultSet rs = pstmt.executeQuery()) {

			while (rs.next()) {

				NoticeDTO notice = new NoticeDTO();

				notice.setNid(rs.getInt("nid"));
				notice.setTitle(rs.getString("title"));
				notice.setContent(rs.getString("content"));
				notice.setAdmin(rs.getString("admin"));
				notice.setCreateday(rs.getString("createday"));
				notice.setImportant(rs.getString("important"));

				list.add(notice);
			}

		} catch (Exception e) {
			System.out.println("NoticeDAO.dashboardNoticeList() 오류");
			e.printStackTrace();
		}

		return list;
	}
}