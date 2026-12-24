package com.delivery;

import static com.util.DBConnection.*;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import org.json.simple.JSONArray;

import com.driver.DriverDTO;
import com.spot.SpotDTO;
import com.util.PasswordUtil;

import jakarta.servlet.ServletContext;

public class DeliveryDAO {
	private Properties props = new Properties();
	private Connection conn;

	public DeliveryDAO() { }

	public DeliveryDAO(ServletContext context) {
		if (context == null) {
			throw new IllegalArgumentException("ServletContext가 null입니다.");
		}
		InputStream input = context.getResourceAsStream("/WEB-INF/sqlMapper/deliveryMapper.xml");

		if (input == null) {
			throw new IllegalArgumentException("deliveryMapper.xml 파일을 찾을 수 없습니다.");
		}
		try {
			props.loadFromXML(input);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	// 배송 상세 정보 가져오기
	public DeliveryDTO getDelivery(DeliveryDTO dto) {
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			conn = getConnection();
			String sql = props.getProperty("getDetail");
			ps = conn.prepareStatement(sql);
			ps.setInt(1, dto.getDid());
			rs = ps.executeQuery();

			if (rs.next()) {
				dto.setDid(rs.getInt("DID"));
				dto.setStatuses(rs.getString("STATUSES"));
				dto.setTr_num(rs.getLong("TR_NUM"));
				dto.setSnd_nm(rs.getString("SND_NM"));
				dto.setSnd_tel(rs.getString("SND_TEL"));
				dto.setRcv_nm(rs.getString("RCV_NM"));
				dto.setRcv_tel(rs.getString("RCV_TEL"));
				dto.setAddress(rs.getString("ADDRESS"));
				dto.setMgr(rs.getString("MGR"));
			}

		} catch (Exception e) {
			System.out.println(e.getMessage());
		} finally {
			close(rs);
			close(ps);
			close(conn);
		}
		return dto;
	}

	// 배송 이력 정보 가져오기
	public List<DeliveryHistoryDTO> getDeliveryHistory(DeliveryHistoryDTO vo) {
		PreparedStatement ps = null;
		ResultSet rs = null;
		List<DeliveryHistoryDTO> list = new ArrayList<DeliveryHistoryDTO>();
		try {
			conn = getConnection();
			String sql = props.getProperty("getHistory");
			ps = conn.prepareStatement(sql);
			ps.setInt(1, vo.getDid());
			rs = ps.executeQuery();
			while (rs.next()) {
				DeliveryHistoryDTO dto = new DeliveryHistoryDTO();
				dto.setId(rs.getInt("ID"));
				dto.setDid(rs.getInt("DID"));
				dto.setStatuses(rs.getString("STATUSES"));
				dto.setDt(rs.getString("DT"));
				dto.setLogin_id(rs.getString("LOGIN_ID"));
				dto.setBranch(rs.getString("BRANCH"));
				list.add(dto);
			}
		} catch (Exception e) {
			System.out.println(e.getMessage());
		} finally {
			close(rs);
			close(ps);
			close(conn);
		}

		return list;

	}

	// 배송 상세 정보 업데이트
	public int deliveryUpdate(DeliveryDTO dto) {
		PreparedStatement ps = null;
		int cnt = 0;
		try {
			conn = getConnection();
			String sql = props.getProperty("deliveryUpdate");
			ps = conn.prepareStatement(sql);

			ps.setString(1, dto.getStatuses());
			ps.setLong(2, dto.getTr_num());
			ps.setString(3, dto.getSnd_nm());
			ps.setString(4, dto.getSnd_tel());
			ps.setString(5, dto.getRcv_nm());
			ps.setString(6, dto.getRcv_tel());
			ps.setString(7, dto.getAddress());
			ps.setString(8, dto.getMgr());
			ps.setInt(9, dto.getDid());
			cnt = ps.executeUpdate();

		} catch (Exception e) {
			rollback(conn);
			e.printStackTrace();
		} finally {
			if (cnt > 0)
				commit(conn);
			else
				rollback(conn);
			close(ps);
			close(conn);
		}

		return cnt;
	}

	// 배송 이력 업데이트
	// 수정한 이력이 배송 건의 마지막 이력이면 배송의 현재 상태도 함께 바꾼다.
	// 화면에서 배송번호도 고칠 수 있으므로, 이력이 다른 배송 건으로 옮겨지는 경우까지 맞춘다.
	public int historyUpdate(DeliveryHistoryDTO vo) {
		PreparedStatement ps = null;
		int cnt = 0;
		boolean success = false;
		try {
			conn = getConnection();
			int newDid = vo.getDid();
			int oldDid = getHistoryDid(vo.getId());
			// 잠그기 전에 읽은 시점의 데이터가 계속 보이지 않도록 읽기를 끝내고 새로 시작한다
			conn.commit();

			// 배송 행이 둘이면 항상 작은 번호부터 잠가 서로 기다리는 상황을 막는다
			boolean locked = lockDelivery(Math.min(oldDid, newDid))
					&& (oldDid == newDid || lockDelivery(Math.max(oldDid, newDid)));

			if (locked && getHistoryDid(vo.getId()) == oldDid) {
				boolean wasLast = isLastHistory(vo.getId(), oldDid);

				ps = conn.prepareStatement(props.getProperty("historyUpdate"));
				ps.setInt(1, newDid);
				ps.setString(2, vo.getStatuses());
				ps.setString(3, vo.getDt());
				ps.setString(4, vo.getLogin_id());
				ps.setString(5, vo.getBranch());
				ps.setInt(6, vo.getId());
				cnt = ps.executeUpdate();
				success = cnt > 0;

				if (success && isLastHistory(vo.getId(), newDid)) {
					success = syncDeliveryStatus(newDid);
				}
				if (success && wasLast && oldDid != newDid) {
					success = syncDeliveryStatus(oldDid);
				}
			}
		} catch (Exception e) {
			success = false;
			e.printStackTrace();
		} finally {
			if (success) commit(conn);
			else rollback(conn);
			close(ps);
			close(conn);
		}

		return success ? cnt : 0;
	}

	// 배송 상세 정보 삭제
	public int deliveryDelete(DeliveryDTO dto) {
		PreparedStatement ps = null;
		int cnt = 0;
		try {
			conn = getConnection();
			String sql = props.getProperty("deliveryDelete");
			ps = conn.prepareStatement(sql);

			ps.setInt(1, dto.getDid());
			cnt = ps.executeUpdate();

		} catch (Exception e) {
			rollback(conn);
			e.printStackTrace();
		} finally {
			if (cnt > 0)
				commit(conn);
			else
				rollback(conn);
			close(ps);
			close(conn);
		}
		return cnt;
	}
	
	// delivery_history에서 마지막 이력 변경시 delivery테이블의 배송상태 같이 변경하기 #################
	public int deliveryStatusUpdate(String lastStatus, int did) {
		PreparedStatement ps = null;
		int cnt = 0;
		try {
			String sql = props.getProperty("deliveryStatusUpdate");
			ps = conn.prepareStatement(sql);
			ps.setString(1, lastStatus);
			ps.setInt(2, did);
			cnt = ps.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			close(ps);
		}
		return cnt;
	}

	// 배송 행 잠그기. 같은 배송 건의 이력 추가·삭제가 한 번에 하나씩 처리되도록 먼저 호출한다.
	// 잠금은 이 트랜잭션이 커밋되거나 롤백될 때 풀린다.
	private boolean lockDelivery(int did) throws SQLException {
		try (PreparedStatement ps = conn.prepareStatement(props.getProperty("lockDelivery"))) {
			ps.setInt(1, did);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	// 배송 건의 마지막 이력. 이력이 없으면 null
	private DeliveryHistoryDTO getLastHistory(int did) throws SQLException {
		try (PreparedStatement ps = conn.prepareStatement(props.getProperty("getLastHistory"))) {
			ps.setInt(1, did);
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) return null;
				DeliveryHistoryDTO last = new DeliveryHistoryDTO();
				last.setId(rs.getInt("ID"));
				last.setStatuses(rs.getString("STATUSES"));
				return last;
			}
		}
	}

	private boolean isLastHistory(int id, int did) throws SQLException {
		DeliveryHistoryDTO last = getLastHistory(did);
		return last != null && last.getId() == id;
	}

	// 이력이 속한 배송번호. 이력이 없으면 0
	private int getHistoryDid(int id) throws SQLException {
		try (PreparedStatement ps = conn.prepareStatement(props.getProperty("getHistoryDid"))) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? rs.getInt("DID") : 0;
			}
		}
	}

	// 배송의 현재 상태를 마지막 이력에 맞춘다. 남은 이력이 없으면 상품준비중이 된다.
	private boolean syncDeliveryStatus(int did) throws SQLException {
		DeliveryHistoryDTO last = getLastHistory(did);
		String status = last != null ? last.getStatuses() : "상품준비중";
		return deliveryStatusUpdate(status, did) > 0;
	}

	// 배송 이력 삭제
	// 마지막 이력인지, 삭제 뒤 상태가 무엇인지는 화면이 보낸 값이 아니라 잠근 뒤 DB에서 확인한다.
	public int historyDelete(DeliveryHistoryDTO vo, int did) {
		PreparedStatement ps = null;
		int cnt = 0;
		boolean success = false;
		try {
			conn = getConnection();
			if (lockDelivery(did)) {
				boolean isLast = isLastHistory(vo.getId(), did);

				ps = conn.prepareStatement(props.getProperty("historyDelete"));
				ps.setInt(1, vo.getId());
				cnt = ps.executeUpdate();
				success = cnt > 0;

				if (success && isLast) {
					success = syncDeliveryStatus(did);
				}
			}
		} catch (Exception e) {
			success = false;
			e.printStackTrace();
		} finally {
			if (success) commit(conn);
			else rollback(conn);
			close(ps);
			close(conn);
		}
		return success ? cnt : 0;
	}

	// 배송이력 추가
	public int historyInsert(DeliveryHistoryDTO vo) {
		PreparedStatement ps = null;
		int cnt = 0;
		boolean success = false;
		try {
			conn = getConnection();
			if (lockDelivery(vo.getDid())) {
				ps = conn.prepareStatement(props.getProperty("historyInsert"));
				ps.setInt(1, vo.getDid());
				ps.setString(2, vo.getStatuses());
				ps.setString(3, vo.getDt());
				ps.setString(4, vo.getLogin_id());
				ps.setString(5, vo.getBranch());
				cnt = ps.executeUpdate();

				success = cnt > 0 && deliveryStatusUpdate(vo.getStatuses(), vo.getDid()) > 0;
			}
		} catch (Exception e) {
			success = false;
			e.printStackTrace();
		} finally {
			if (success) commit(conn);
			else rollback(conn);
			close(ps);
			close(conn);
		}
		return success ? cnt : 0;
	}

	// 관리자 로그인
	public AdminDTO ad_login(String login_id, String password) {
		PreparedStatement ps = null;
		ResultSet rs = null;
		AdminDTO admin = null;
		try {
			String sql = props.getProperty("AdminLogin");
			conn = getConnection();
			ps = conn.prepareStatement(sql);
			ps.setString(1, login_id);
			rs = ps.executeQuery();
			if (rs.next() && PasswordUtil.matches(password, rs.getString("PASSWORD"))) {
				admin = new AdminDTO();
				admin.setAdmin_no(rs.getString("ADMIN_NO"));
				admin.setLogin_id(rs.getString("LOGIN_ID"));
				admin.setAdmin_nm(rs.getString("ADMIN_NM"));
				admin.setAdmin_tel(rs.getString("ADMIN_TEL"));
				admin.setAdmin_status(rs.getString("ADMIN_STATUS"));
				admin.setRegistered_at(rs.getString("REGISTERED_AT"));
				admin.setRetired_at(rs.getString("RETIRED_AT"));
			}

		} catch (Exception e) {
			rollback(conn);
			e.printStackTrace();
		} finally {
			commit(conn);
			close(rs);
			close(ps);
			close(conn);
		}
		return admin;
	}

	// 배송등록
	public int create(DeliveryDTO dto) {
		PreparedStatement ps = null;
		int resultCnt = 0;
		boolean result = false;
		try {
			String sql = props.getProperty("deliveryCreate");
			conn = getConnection();
			ps = conn.prepareStatement(sql);
			ps.setString(1, dto.getStatuses());
			ps.setLong(2, dto.getTr_num());
			ps.setString(3, dto.getSnd_nm());
			ps.setString(4, dto.getSnd_tel());
			ps.setString(5, dto.getRcv_nm());
			ps.setString(6, dto.getRcv_tel());
			ps.setString(7, dto.getAddress());
			ps.setString(8, dto.getMgr());

			resultCnt = ps.executeUpdate();
			if (resultCnt > 0)
				result = true;

		} catch (Exception e) {
			rollback(conn);
			System.out.println(e.getMessage());
		} finally {
			if (result)
				commit(conn);
			else
				rollback(conn);
			close(ps);
			close(conn);
		}

		return resultCnt;
	}

	public int getListCount() {
		Statement st = null;
		ResultSet rs = null;
		int totalListCnt = 0;
		try {
			conn = getConnection();
			String sql = props.getProperty("deliveryTotalListCount");
			st = conn.createStatement();
			rs = st.executeQuery(sql);
			while (rs.next()) {
				totalListCnt = rs.getInt(1);
			}

		} catch (Exception e) {
			System.out.println(e.getMessage());
		} finally {
			close(rs);
			close(st);
			close(conn);
		}

		return totalListCnt;
	}

	public ArrayList<DeliveryDTO> deliveryList(int page, int limit) {
		PreparedStatement st = null;
		ResultSet rs = null;
		ArrayList<DeliveryDTO> deliveryList = new ArrayList<>();
		try {
			conn = getConnection();
			String sql = props.getProperty("deliveryList");
			st = conn.prepareStatement(sql);
			st.setInt(1, limit);
			st.setInt(2, (page - 1) * limit);

			rs = st.executeQuery();
			while (rs.next()) {
				DeliveryDTO vo = new DeliveryDTO();
				vo.setDid(rs.getInt("DID"));
				vo.setStatuses(rs.getString("STATUSES"));
				vo.setTr_num(rs.getLong("TR_NUM"));
				vo.setSnd_nm(rs.getString("SND_NM"));
				vo.setSnd_tel(rs.getString("SND_TEL"));
				vo.setRcv_nm(rs.getString("RCV_NM"));
				vo.setRcv_tel(rs.getString("RCV_TEL"));
				vo.setAddress(rs.getString("ADDRESS"));
				vo.setMgr(rs.getString("MGR"));
				deliveryList.add(vo);
			}

		} catch (Exception e) {
			System.out.println(e.getMessage());
		} finally {
			close(rs);
			close(st);
			close(conn);
		}

		return deliveryList;
	}

	// 배송 상태별 개수
	public int getStatusCount(String status) {

		PreparedStatement ps = null;
		ResultSet rs = null;

		int count = 0;

		try {
			conn = getConnection();

			String sql = props.getProperty("deliveryStatusCount");

			ps = conn.prepareStatement(sql);
			ps.setString(1, status);

			rs = ps.executeQuery();

			if (rs.next()) {
				count = rs.getInt(1);
			}

		} catch (Exception e) {
			e.printStackTrace();

		} finally {
			close(rs);
			close(ps);
			close(conn);
		}

		return count;
	}

	// 담당id목록
	public JSONArray mgrList() {
		JSONArray mgrList = new JSONArray();
		PreparedStatement ps = null;
		ResultSet rs = null;

		try {
			String sql = props.getProperty("MgrList");
			conn = getConnection();
			ps = conn.prepareStatement(sql);
			rs = ps.executeQuery();

			while (rs.next()) {
				mgrList.add(rs.getString("LOGIN_ID"));
			}
		} catch (Exception e) {
			System.out.println(e.getMessage());
		} finally {
			close(rs);
			close(ps);
			close(conn);
		}

		return mgrList;
	}

	// 최근 7일 접수 / 배송 추이
	public List<DeliveryHistoryDTO> getDeliveryTrend() {

		PreparedStatement ps = null;
		ResultSet rs = null;

		List<DeliveryHistoryDTO> list = new ArrayList<DeliveryHistoryDTO>();

		try {

			conn = getConnection();

			String sql = props.getProperty("deliveryTrend");

			ps = conn.prepareStatement(sql);

			rs = ps.executeQuery();

			while (rs.next()) {

				DeliveryHistoryDTO dto = new DeliveryHistoryDTO();

				dto.setDt(rs.getString("DT"));

				dto.setId(rs.getInt("RECEIVED"));

				dto.setDid(rs.getInt("DELIVERED"));

				list.add(dto);
			}

		} catch (Exception e) {

			System.out.println("DeliveryDAO.getDeliveryTrend() 오류");

			e.printStackTrace();

		} finally {

			close(rs);
			close(ps);
			close(conn);
		}

		return list;
	}

	// 최근 배송 이력
	public List<DeliveryHistoryDTO> getRecentHistory() {

		PreparedStatement ps = null;
		ResultSet rs = null;

		List<DeliveryHistoryDTO> list = new ArrayList<DeliveryHistoryDTO>();

		try {
			conn = getConnection();
			String sql = props.getProperty("recentHistory");
			ps = conn.prepareStatement(sql);
			rs = ps.executeQuery();

			while (rs.next()) {
				DeliveryHistoryDTO dto = new DeliveryHistoryDTO();
				dto.setId(rs.getInt("ID"));
				dto.setDid(rs.getInt("DID"));
				dto.setStatuses(rs.getString("STATUSES"));
				dto.setDt(rs.getString("DT"));
				dto.setLogin_id(rs.getString("LOGIN_ID"));
				dto.setBranch(rs.getString("BRANCH"));
				dto.setDriver_nm(rs.getString("DRIVER_NM"));
				list.add(dto);
			}

		} catch (Exception e) {
			e.printStackTrace();

		} finally {

			close(rs);
			close(ps);
			close(conn);
		}

		return list;
	}

	// 지점별 배송 현황
	public List<DeliveryHistoryDTO> getBranchDeliveryStatus() {

		PreparedStatement ps = null;
		ResultSet rs = null;

		List<DeliveryHistoryDTO> list = new ArrayList<DeliveryHistoryDTO>();

		try {

			conn = getConnection();
			String sql = props.getProperty("branchDeliveryStatus");
			ps = conn.prepareStatement(sql);
			rs = ps.executeQuery();

			while (rs.next()) {

				DeliveryHistoryDTO dto = new DeliveryHistoryDTO();

				dto.setBranch(rs.getString("BRANCH"));
				dto.setReadyCount(rs.getInt("READY_COUNT"));
				dto.setIngCount(rs.getInt("ING_COUNT"));
				dto.setCompleteCount(rs.getInt("COMPLETE_COUNT"));
				dto.setTotalCount(rs.getInt("TOTAL_COUNT"));
				dto.setProductReadyCount(rs.getInt("PRODUCT_READY_COUNT"));

				list.add(dto);
			}

		} catch (Exception e) {

			e.printStackTrace();

		} finally {

			close(rs);
			close(ps);
			close(conn);
		}
		return list;
	}

	// 배송기사 한 명의 배송목록리스트
	public List<ArrayList<Object>> getTodayDeliveries(String driverId, int startRow, int pageSize, String statuses) {
		List<ArrayList<Object>> list = new ArrayList<>();
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			conn = getConnection();
			String sql = "SELECT  d.did , d.tr_num, d.statuses, "
					+ "h.id, (SELECT MAX(id) FROM delivery_history dh WHERE dh.did = d.did) maxID, "
					+ "(SELECT COUNT(*) FROM delivery_history dh WHERE dh.did = d.did) cnt, "
					+ "d.snd_nm, d.snd_tel, d.rcv_nm, d.rcv_tel, d.address , " + "l.spot_code , s.spot_name, h.dt, "
					+ "l.driver_no, l.login_id, l.driver_nm, l.driver_tel " + "from delivery d "
					+ "JOIN delivery_history h " + "ON d.did = h.did " + "JOIN driver_list l "
					+ "ON l.login_id = h.login_id " + "JOIN spot s " + "ON s.spot_code = l.SPOT_CODE "
					+ "WHERE l.login_id = ? ";
			if (!statuses.equals("ALL"))
				sql += " and d.statuses = ? ";
			sql += "limit ? offset ?";

			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, driverId);
			if (!statuses.equals("ALL")) {
				pstmt.setString(2, statuses);
				pstmt.setInt(3, pageSize);
				pstmt.setInt(4, startRow);
			} else {
				pstmt.setInt(2, pageSize);
				pstmt.setInt(3, startRow);
			}

			rs = pstmt.executeQuery();

			while (rs.next()) {
				list.add(toOneDriverDeliveryDTO(rs));
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			close(rs);
			close(pstmt);
			close(conn);
		}

		return list;
	}

	// 배송기사 1명의 배송목록 1개의 상세보기
	public ArrayList<Object> getDetail(String loginId, String tr_num) {
		ArrayList<Object> list = null;
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			conn = getConnection();
			String sql = "SELECT  d.did , d.tr_num, d.statuses, "
					+ "h.id, (SELECT MAX(id) FROM delivery_history dh WHERE dh.did = d.did) maxID, "
					+ "(SELECT COUNT(*) FROM delivery_history dh WHERE dh.did = d.did) cnt, "
					+ "d.snd_nm, d.snd_tel, d.rcv_nm, d.rcv_tel, d.address ," + "l.spot_code , s.spot_name, h.dt, "
					+ "l.driver_no, l.login_id, l.driver_nm, l.driver_tel " + "from delivery d "
					+ "JOIN delivery_history h " + "ON d.did = h.did " + "JOIN driver_list l "
					+ "ON l.login_id = h.login_id " + "JOIN spot s " + "ON s.spot_code = l.SPOT_CODE "
					+ "WHERE l.login_id=? AND  d.tr_num=? ";

			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, loginId);
			pstmt.setLong(2, Long.parseLong(tr_num));

			rs = pstmt.executeQuery();
			if (rs.next()) {
				list = toOneDriverDeliveryDTO(rs);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			close(conn);
			close(pstmt);
			close(rs);
		}
		return list;
	}

	// 배송기사 목록 확인해서 받아오는 로직(4개 테이블 조인 - delivery, deliver_history, driver_list,
	// spot)
	private ArrayList<Object> toOneDriverDeliveryDTO(ResultSet rs) throws Exception {
		ArrayList<Object> list = new ArrayList<Object>();
		DeliveryDTO dlvo = new DeliveryDTO(); // [0]
		dlvo.setDid(rs.getInt("DID"));
		dlvo.setTr_num(rs.getLong("TR_NUM"));
		dlvo.setStatuses(rs.getString("STATUSES"));
		dlvo.setSnd_nm(rs.getString("SND_NM"));
		dlvo.setSnd_tel(rs.getString("SND_TEL"));
		dlvo.setRcv_nm(rs.getString("RCV_NM"));
		dlvo.setRcv_tel(rs.getString("RCV_TEL"));
		dlvo.setAddress(rs.getString("ADDRESS"));
		list.add(dlvo);

		DriverDTO dto = new DriverDTO(); // [1]
		dto.setDriver_no(rs.getInt("DRIVER_NO"));
		dto.setLogin_id(rs.getString("LOGIN_ID"));
		dto.setDriver_nm(rs.getString("DRIVER_NM"));
		dto.setDriver_tel(rs.getString("DRIVER_TEL"));
		list.add(dto);

		SpotDTO spvo = new SpotDTO(); // [2]
		dto.setSpot_code(rs.getString("SPOT_CODE"));
		dto.setSpot_name(rs.getString("SPOT_NAME"));
		list.add(spvo);

		DeliveryHistoryDTO hvo = new DeliveryHistoryDTO(); // [3]
		hvo.setDt(rs.getString("DT"));
		hvo.setId(rs.getInt("ID"));
		hvo.setMaxId(rs.getInt("MAXID"));
		hvo.setCnt(rs.getInt("CNT"));
		list.add(hvo);

		return list;
	}
	
	// index 페이지 배송기사별, 상태별 배송 건수 조회
//	public int getDeliveryCountByStatus(String driverId, String status) {
//	    int count = 0;
//	    Connection conn = null;
//	    PreparedStatement pstmt = null;
//	    ResultSet rs = null;
//
//	    try {
//	        conn = getConnection();
//	        String sql = "SELECT COUNT(*) FROM delivery WHERE mgr = ?";
//	        
//	        if (status != null && !status.equals("ALL")) {
//	            sql += " AND statuses = ?";
//	        }
//
//	        pstmt = conn.prepareStatement(sql);
//	        pstmt.setString(1, driverId);
//	        
//	        if (status != null && !status.equals("ALL")) {
//	            pstmt.setString(2, status);
//	        }
//
//	        rs = pstmt.executeQuery();
//	        if (rs.next()) {
//	            count = rs.getInt(1);
//	        }
//	    } catch (Exception e) {
//	        e.printStackTrace();
//	    } finally {
//	        close(rs);
//	        close(pstmt);
//	        close(conn);
//	    }
//	    return count;
//	}

	
	// 검색 리스트 수
	public int getSearchListCount(String keyword) {
		int listCount = 0;
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		// 운송장번호(tr_num) 기준 검색 (숫자 검색 및 LIKE 검색 모두 지원)
		try {
			String sql = props.getProperty("SearchListCount");
			conn = getConnection();
			
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, "%" + keyword + "%");
			rs = pstmt.executeQuery();

			if (rs.next()) {
				listCount = rs.getInt(1);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			close(rs);
			close(pstmt);
			close(conn);
		}

		return listCount;
	}
	
	// 배송 검색 리스트 수
	public ArrayList<DeliveryDTO> getSearchDeliveryList(String keyword, int page, int limit) {
		ArrayList<DeliveryDTO> deliveryList = new ArrayList<>();
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		int startRow = (page - 1) * limit; // 시작 행 위치 (MySQL 기준)
		try {
			String sql = props.getProperty("SearchDeliveryList");
			conn = getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, "%" + keyword + "%");
			pstmt.setInt(2, startRow);
			pstmt.setInt(3, limit);
			rs = pstmt.executeQuery();

			while (rs.next()) {
				DeliveryDTO delivery = new DeliveryDTO();
				delivery.setDid(rs.getInt("did"));
				delivery.setStatuses(rs.getString("statuses"));
				delivery.setTr_num(rs.getLong("tr_num"));
				delivery.setSnd_nm(rs.getString("snd_nm"));
				delivery.setSnd_tel(rs.getString("snd_tel"));
				delivery.setRcv_nm(rs.getString("rcv_nm"));
				delivery.setRcv_tel(rs.getString("rcv_tel"));
				delivery.setAddress(rs.getString("address"));
				delivery.setMgr(rs.getString("mgr"));

				deliveryList.add(delivery);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			close(rs);
			close(pstmt);
			close(conn);
		}

		return deliveryList;
	}

}
