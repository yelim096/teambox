package com.spot;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import com.util.DBConnection;

import jakarta.servlet.ServletContext;

public class SpotDAO {

	private final Properties props = new Properties();

	public SpotDAO(ServletContext context) {
		if (context == null) {
			throw new IllegalArgumentException("ServletContext가 null입니다.");
		}

		try (InputStream input = context.getResourceAsStream("/WEB-INF/sqlMapper/spotMapper.xml")) {

			if (input == null) {
				throw new RuntimeException("spotMapper.xml 파일을 찾을 수 없습니다.");
			}

			props.loadFromXML(input);


		} catch (IOException e) {
			throw new RuntimeException("spotMapper.xml 로딩 실패", e);
		}
	}

	private String getQuery(String key) {
		String sql = props.getProperty(key);

		if (sql == null) {
			throw new RuntimeException("spotMapper.xml에 SQL key가 없습니다 : " + key);
		}

		return sql;
	}

	// 지점 등록
	public int createSpot(SpotDTO spot) {
		String sql = getQuery("spotCreate");
		int result = 0;

		try (Connection conn = DBConnection.getConnection()) {
			try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
				pstmt.setString(1, spot.getSpotCode());
				pstmt.setString(2, spot.getSpotName());
				pstmt.setString(3, spot.getManager());
				pstmt.setString(4, spot.getPhone());
				pstmt.setString(5, spot.getAddress());
				pstmt.setDate(6, Date.valueOf(spot.getRegDate()));
				pstmt.setString(7, spot.getStatus());
				pstmt.setString(8, spot.getMemo());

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
			System.out.println("SpotDAO.createSpot() 오류");
			e.printStackTrace();
		}

		return result;
	}

	// 지점 목록 조회
	public List<SpotDTO> getSpotList() {

		String sql = getQuery("spotList");
		List<SpotDTO> spotList = new ArrayList<>();

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql);
				ResultSet rs = pstmt.executeQuery()) {

			while (rs.next()) {

				SpotDTO spot = new SpotDTO();

				spot.setSid(rs.getInt("sid"));
				spot.setSpotCode(rs.getString("spot_code"));
				spot.setSpotName(rs.getString("spot_name"));
				spot.setManager(rs.getString("manager"));
				spot.setPhone(rs.getString("phone"));
				spot.setAddress(rs.getString("address"));
				spot.setRegDate(rs.getString("reg_date"));
				spot.setStatus(rs.getString("status"));

				spotList.add(spot);
			}

		} catch (Exception e) {
			System.out.println("SpotDAO.getSpotList() 오류");
			e.printStackTrace();
		}

		return spotList;
	}

	// 검색된 지점 개수
	public int getSearchListCount(String keyword) {

		String sql = getQuery("spotSearchListCount");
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
			System.out.println("SpotDAO의 getSearchListCount메소드 에러");
			e.printStackTrace();
		}

		return totalListCnt;
	}

	// 검색된 지점 페이징 목록
	public ArrayList<SpotDTO> searchSpotList(int page, int limit, String keyword) {

		String sql = getQuery("spotSearchPaging");
		ArrayList<SpotDTO> list = new ArrayList<>();

		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, keyword);
			pstmt.setString(2, keyword);
			pstmt.setString(3, keyword);
			pstmt.setInt(4, limit);
			pstmt.setInt(5, (page - 1) * limit);

			try (ResultSet rs = pstmt.executeQuery()) {

				while (rs.next()) {

					SpotDTO spot = new SpotDTO();

					spot.setSid(rs.getInt("sid"));
					spot.setSpotCode(rs.getString("spot_code"));
					spot.setSpotName(rs.getString("spot_name"));
					spot.setManager(rs.getString("manager"));
					spot.setPhone(rs.getString("phone"));
					spot.setAddress(rs.getString("address"));
					spot.setRegDate(rs.getString("reg_date"));
					spot.setStatus(rs.getString("status"));

					list.add(spot);
				}
			}

		} catch (Exception e) {
			System.out.println("SpotDAO의 searchSpotList메소드 에러");
			e.printStackTrace();
		}

		return list;
	}

	// 상태 + 검색 지점 개수
	public int getStatusSearchListCount(String status, String keyword) {

		String sql = getQuery("spotStatusSearchListCount");
		int totalListCnt = 0;

		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, status);
			pstmt.setString(2, keyword);
			pstmt.setString(3, keyword);
			pstmt.setString(4, keyword);

			try (ResultSet rs = pstmt.executeQuery()) {

				if (rs.next()) {
					totalListCnt = rs.getInt("TOTALCNT");
				}
			}

		} catch (Exception e) {
			System.out.println("SpotDAO의 getStatusSearchListCount메소드 에러");
			e.printStackTrace();
		}

		return totalListCnt;
	}

	// 상태 + 검색 지점 페이징
	public ArrayList<SpotDTO> statusSearchSpotList(int page, int limit, String status, String keyword) {

		String sql = getQuery("spotStatusSearchPaging");
		ArrayList<SpotDTO> list = new ArrayList<>();

		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, status);
			pstmt.setString(2, keyword);
			pstmt.setString(3, keyword);
			pstmt.setString(4, keyword);
			pstmt.setInt(5, limit);
			pstmt.setInt(6, (page - 1) * limit);

			try (ResultSet rs = pstmt.executeQuery()) {

				while (rs.next()) {

					SpotDTO spot = new SpotDTO();

					spot.setSid(rs.getInt("sid"));
					spot.setSpotCode(rs.getString("spot_code"));
					spot.setSpotName(rs.getString("spot_name"));
					spot.setManager(rs.getString("manager"));
					spot.setPhone(rs.getString("phone"));
					spot.setAddress(rs.getString("address"));
					spot.setRegDate(rs.getString("reg_date"));
					spot.setStatus(rs.getString("status"));

					list.add(spot);
				}
			}

		} catch (Exception e) {
			System.out.println("SpotDAO의 statusSearchSpotList메소드 에러");
			e.printStackTrace();
		}

		return list;
	}

	// 상태별 전체 지점 개수
	public int getListCount(String status) {

		String sql = getQuery("spotStatusListCount");
		int totalListCnt = 0;

		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, status);

			try (ResultSet rs = pstmt.executeQuery()) {

				if (rs.next()) {
					totalListCnt = rs.getInt("TOTALCNT");
				}
			}

		} catch (Exception e) {
			System.out.println("SpotDAO의 상태별 getListCount메소드 에러");
			e.printStackTrace();
		}

		return totalListCnt;
	}

	// 상태별 지점 페이징
	public ArrayList<SpotDTO> spotList(int page, int limit, String status) {

		String sql = getQuery("spotStatusPaging");
		ArrayList<SpotDTO> list = new ArrayList<>();

		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, status);
			pstmt.setInt(2, limit);
			pstmt.setInt(3, (page - 1) * limit);

			try (ResultSet rs = pstmt.executeQuery()) {

				while (rs.next()) {

					SpotDTO spot = new SpotDTO();

					spot.setSid(rs.getInt("sid"));
					spot.setSpotCode(rs.getString("spot_code"));
					spot.setSpotName(rs.getString("spot_name"));
					spot.setManager(rs.getString("manager"));
					spot.setPhone(rs.getString("phone"));
					spot.setAddress(rs.getString("address"));
					spot.setRegDate(rs.getString("reg_date"));
					spot.setStatus(rs.getString("status"));

					list.add(spot);
				}
			}

		} catch (Exception e) {
			System.out.println("SpotDAO의 상태별 spotList메소드 에러");
			e.printStackTrace();
		}

		return list;
	}

	// 지점 상세 조회
	public SpotDTO getSpot(int sid) {

		String sql = getQuery("spotDetail");
		SpotDTO spot = null;

		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, sid);

			try (ResultSet rs = pstmt.executeQuery()) {

				if (rs.next()) {

					spot = new SpotDTO();

					spot.setSid(rs.getInt("sid"));
					spot.setSpotCode(rs.getString("spot_code"));
					spot.setSpotName(rs.getString("spot_name"));
					spot.setManager(rs.getString("manager"));
					spot.setPhone(rs.getString("phone"));
					spot.setAddress(rs.getString("address"));
					spot.setRegDate(rs.getString("reg_date"));
					spot.setStatus(rs.getString("status"));
					spot.setMemo(rs.getString("memo"));
				}
			}

		} catch (Exception e) {
			System.out.println("SpotDAO.getSpot() 오류");
			e.printStackTrace();
		}

		return spot;
	}

	// 지점 수정  #################################################################
	public int updateSpot(SpotDTO spot) {
		String sql = getQuery("spotUpdate");
		int result = 0;
		int result1 = 0;
		int result2 = 0;
		Connection conn = null;
		PreparedStatement pstmt = null;
		try{
			conn = DBConnection.getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, spot.getSpotCode());
			pstmt.setString(2, spot.getSpotName());
			pstmt.setString(3, spot.getManager());
			pstmt.setString(4, spot.getPhone());
			pstmt.setString(5, spot.getAddress());
			pstmt.setDate(6, Date.valueOf(spot.getRegDate()));
			pstmt.setString(7, spot.getStatus());
			pstmt.setString(8, spot.getMemo());
			pstmt.setInt(9, spot.getSid());

			result = pstmt.executeUpdate();
			
			// delivery_history의 지점정보 변경
			sql = getQuery("deliveryHistorySpotUpdate");
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1 , spot.getSpotCode());
			pstmt.setString(2 , spot.getSpotName());
			pstmt.setString(3 , spot.getOld_spotCode());
			
			result1 = pstmt.executeUpdate();
			
			// driver_list의 지점정보 변경
			sql = getQuery("driverListUpdate");
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1 , spot.getSpotCode());
			pstmt.setString(2 , spot.getOld_spotCode());
			
			result2 = pstmt.executeUpdate();
			
		} catch (Exception e) {
			DBConnection.rollback(conn);
			System.out.println("SpotDAO.updateSpot() 오류");
			e.printStackTrace();
		}finally{
			if (result > 0 && result1 > 0 && result2 > 0) {
				DBConnection.commit(conn);
			} else {
				DBConnection.rollback(conn);
			}
			DBConnection.close(pstmt);
			DBConnection.close(conn);
		}

		return result;
	}

	// 지점 삭제
	public int deleteSpot(int sid) {
		String sql = getQuery("spotDelete");
		int result = 0;

		try (Connection conn = DBConnection.getConnection()) {
			try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
				pstmt.setInt(1, sid);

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
			System.out.println("SpotDAO.deleteSpot() 오류");
			e.printStackTrace();
		}

		return result;
	}

	// 전체 지점 개수 가져오기
	public int getListCount() {

		String sql = getQuery("spotTotalListCount");
		int totalListCnt = 0;

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql);
				ResultSet rs = pstmt.executeQuery()) {

			if (rs.next()) {
				totalListCnt = rs.getInt("TOTALCNT");
			}

		} catch (Exception e) {
			System.out.println("SpotDAO의 getListCount메소드 에러");
			e.printStackTrace();
		}

		return totalListCnt;
	}

	// 지점 목록 페이징
	public ArrayList<SpotDTO> spotList(int page, int limit) {

		String sql = getQuery("spotPaging");
		ArrayList<SpotDTO> list = new ArrayList<>();

		try (Connection conn = DBConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, limit);
			pstmt.setInt(2, (page - 1) * limit);

			try (ResultSet rs = pstmt.executeQuery()) {

				while (rs.next()) {

					SpotDTO spot = new SpotDTO();

					spot.setSid(rs.getInt("sid"));
					spot.setSpotCode(rs.getString("spot_code"));
					spot.setSpotName(rs.getString("spot_name"));
					spot.setManager(rs.getString("manager"));
					spot.setPhone(rs.getString("phone"));
					spot.setAddress(rs.getString("address"));
					spot.setRegDate(rs.getString("reg_date"));
					spot.setStatus(rs.getString("status"));

					list.add(spot);
				}
			}

		} catch (Exception e) {
			System.out.println("SpotDAO의 spotList메소드 에러");
			e.printStackTrace();
		}

		return list;
	}

	// 활성 지점 목록 조회
	public List<SpotDTO> getSpotListCode() {

		List<SpotDTO> spotList = new ArrayList<>();
		String sql = getQuery("spotCode");

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql);
				ResultSet rs = pstmt.executeQuery()) {

			while (rs.next()) {

				SpotDTO spot = new SpotDTO();

				spot.setSpotCode(rs.getString("SPOT_CODE"));
				spot.setSpotName(rs.getString("SPOT_NAME"));

				spotList.add(spot);
			}

		} catch (Exception e) {
			System.out.println("SpotDAO.getSpotListCode() 오류");
			e.printStackTrace();
		}

		return spotList;
	}
}