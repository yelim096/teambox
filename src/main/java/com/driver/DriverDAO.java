package com.driver;

import static com.util.DBConnection.close;
import static com.util.DBConnection.commit;
import static com.util.DBConnection.getConnection;
import static com.util.DBConnection.rollback;

import java.io.File;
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

import jakarta.servlet.ServletContext;

public class DriverDAO {
	private Properties props = new Properties();
	private Connection conn;

	
	public DriverDAO() {}
	public DriverDAO(ServletContext context) {
	    if (context == null) {
	        throw new IllegalArgumentException("ServletContext가 null입니다.");
	    }
	    InputStream input =
	        context.getResourceAsStream(
	            "/WEB-INF/sqlMapper/driverMapper.xml"
	        );
	    try {
	        props.loadFromXML(input);
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	}
	

    public List<DriverDTO> getTodayDeliveries(String driverId, String status, int startRow, int pageSize) {
        List<DriverDTO> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT tr_num, rcv_nm, rcv_tel, address, statuses, mgr FROM delivery WHERE mgr = ?");

            if (status != null && !status.equals("ALL")) {
                sql.append(" AND statuses = ?");
            }
            sql.append(" LIMIT ?, ?");

            pstmt = conn.prepareStatement(sql.toString());
            
            int idx = 1;
            pstmt.setString(idx++, driverId);
            if (status != null && !status.equals("ALL")) {
                pstmt.setString(idx++, status);
            }
            pstmt.setInt(idx++, startRow);
            pstmt.setInt(idx++, pageSize);

            rs = pstmt.executeQuery();

            while (rs.next()) {
                DriverDTO dto = new DriverDTO();
                dto.setTrackingNo(String.valueOf(rs.getInt("tr_num"))); 
                dto.setRecipientName(rs.getString("rcv_nm"));
                dto.setRecipientPhone(rs.getString("rcv_tel"));
                dto.setAddress(rs.getString("address"));
                dto.setStatus(rs.getString("statuses"));
                dto.setMgr(rs.getString("mgr"));
                list.add(dto);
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

    public int getDeliveryCountByStatus(String driverId, String status) {
        int count = 0;
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT COUNT(*) from delivery d JOIN delivery_history h ON d.did = h.did "
            		+ "JOIN driver_list l ON l.login_id = h.login_id JOIN spot s ON s.spot_code = l.SPOT_CODE WHERE l.login_id = ?");

            if (status != null && !status.equals("ALL")) {
                sql.append(" AND d.statuses = ?");
            }

            pstmt = conn.prepareStatement(sql.toString());
            int idx = 1;
            pstmt.setString(idx++, driverId);
            if (status != null && !status.equals("ALL")) {
                pstmt.setString(idx++, status);
            }
            rs = pstmt.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            close(conn); 
            close(pstmt);
            close(rs);
        }
        return count;
    }

    public DriverDTO getDetail(String trackingNo) {
        DriverDTO dto = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            String sql = "SELECT tr_num, rcv_nm, rcv_tel, address, statuses, mgr FROM delivery WHERE tr_num = ?";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, Integer.parseInt(trackingNo));

            rs = pstmt.executeQuery();
            if (rs.next()) {
                dto = new DriverDTO();
                dto.setTrackingNo(String.valueOf(rs.getInt("tr_num")));
                dto.setRecipientName(rs.getString("rcv_nm"));
                dto.setRecipientPhone(rs.getString("rcv_tel"));
                dto.setAddress(rs.getString("address"));
                dto.setStatus(rs.getString("statuses"));
                dto.setMgr(rs.getString("mgr"));
                
                dto.setDispatchDate("2026-08-24 09:00:00");
                dto.setDriverName("담당기사");
                dto.setDriverCode("D-101");
                dto.setDeliveryMessage("부재시 문앞에 놓아주세요.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
           close(conn);
           close(pstmt);
           close(rs);
        }
        return dto;
    }

    public int updateStatus(String trackingNo, String status, String login_id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        int result = 0;
        int result1 = 0;

        try {
            conn = getConnection();
            String sql = "UPDATE delivery SET statuses = ? WHERE tr_num = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setLong(2, Long.parseLong(trackingNo));
            result = pstmt.executeUpdate();
            
            
            if(result > 0) {
            	sql = "UPDATE delivery_history h SET statuses = ? "
            			+ "WHERE h.did = (SELECT d.did FROM delivery d WHERE d.tr_num = ?) AND h.login_id = ?";
            	pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, status);
                pstmt.setLong(2, Long.parseLong(trackingNo));
                pstmt.setString(3, login_id);
                result1 = pstmt.executeUpdate();
            }
            
        } catch (Exception e) {
        	rollback(conn);
            e.printStackTrace();
        } finally {
        	if(result > 0 && result1 > 0) {
        		commit(conn);
        	}else {
        		rollback(conn);
        	}
            close(conn);
            close(pstmt);
        }
        return result;
    }

    public DriverDTO loginCheck(String loginId, String password) {
        DriverDTO dto = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            String sql = "SELECT driver_no, login_id, driver_nm, driver_tel FROM driver_list WHERE login_id = ? AND password = ?";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, loginId);
            pstmt.setString(2, password);

            rs = pstmt.executeQuery();
            if (rs.next()) {
                dto = new DriverDTO();
                dto.setDriverCode(rs.getString("driver_no"));
                dto.setLogin_id(rs.getString("login_id"));
                dto.setDriverName(rs.getString("driver_nm"));
                dto.setRecipientPhone(rs.getString("driver_tel"));
                dto.setMgr(rs.getString("login_id"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
        	close(conn); 
        	close(pstmt); 
        	close(rs);
        }
        return dto;
    }
    
    // 배송기사 로그인
 	public DriverListDTO login(String id, String pw) {
 		PreparedStatement ps = null;
 		ResultSet rs = null;
 		DriverListDTO dto = null;
 		try {
 			conn = getConnection();
 			String sql = props.getProperty("driverLogin");
 			ps = conn.prepareStatement(sql);
 			ps.setString(1, id);
 			ps.setString(2, pw);
 			rs = ps.executeQuery();

 			if (rs.next()) {
 				dto = new DriverListDTO();
 				dto.setDriver_no(rs.getInt("DRIVER_NO"));
 				dto.setLogin_Id(rs.getString("LOGIN_ID"));
 				dto.setPassword(rs.getString("PASSWORD"));
 				dto.setDriver_nm(rs.getString("DRIVER_NM"));
 				dto.setDriver_tel(rs.getString("DRIVER_TEL"));
 				dto.setDriver_status(rs.getString("DRIVER_STATUS"));
 				dto.setRegistered_at(rs.getString("REGISTERED_AT"));
 				dto.setRetired_at(rs.getString("RETIRED_AT"));
 			}
 			System.out.println(dto);
 		} catch (Exception e) {
 			System.out.println(e.getMessage());
 		} finally {
 			close(rs);
 			close(ps);
 			close(conn);
 		}
 		return dto;
 	}


 	// 등록 전 화면에 보여줄 다음 기사번호
 	public int nextDriverNo() {
 		PreparedStatement ps = null;
 		ResultSet rs = null;
 		try {
 			conn = getConnection();
 			if (conn == null)
 				return 1;

 			ps = conn.prepareStatement(props.getProperty("nextDriverNo"));
 			rs = ps.executeQuery();
 			if (rs.next())
 				return rs.getInt(1);
 		} catch (Exception e) {
 			e.printStackTrace();
 		} finally {
 			close(rs);
 			close(ps);
 			close(conn);
 			conn = null;
 		}
 		return 1;
 	}

 	// 배송기사 등록 + 이미지 등록을 하나의 트랜잭션으로 처리
 	public int driverInsert(DriverDTO dto) {
 		PreparedStatement ps = null;
 		PreparedStatement imgPs = null;
 		ResultSet rs = null;
 		int cnt = 0;

 		try {
 			conn = getConnection();
 			if (conn == null) {
 				System.out.println("DriverDAO.driverInsert(): DB 연결 실패");
 				return 0;
 			}

 			conn.setAutoCommit(false);

 			ps = conn.prepareStatement(props.getProperty("insertDriver"), Statement.RETURN_GENERATED_KEYS);
 			ps.setString(1, dto.getLogin_id());
 			ps.setString(2, dto.getPassword());
 			ps.setString(3, dto.getDriver_nm());
 			ps.setString(4, dto.getDriver_tel());
 			ps.setString(5, dto.getSpot_code());
 			ps.setString(6, dto.getDriver_status());

 			cnt = ps.executeUpdate();
 			if (cnt == 0) {
 				rollback(conn);
 				return 0;
 			}

 			rs = ps.getGeneratedKeys();
 			if (!rs.next()) {
 				rollback(conn);
 				return 0;
 			}
 			int driverNo = rs.getInt(1);
 			dto.setDriver_no(driverNo);

 			// 사진을 선택한 경우에만 IMGFILE에 저장
 			if (dto.getSaved_name() != null && !dto.getSaved_name().isBlank()) {
 				imgPs = conn.prepareStatement(props.getProperty("insertDriverImage"));
 				imgPs.setInt(1, driverNo);
 				imgPs.setString(2, dto.getOriginal_img());
 				imgPs.setString(3, dto.getSaved_name());
 				imgPs.setString(4, dto.getFile_path());
 				imgPs.executeUpdate();
 			}

 			commit(conn);
 			return cnt;

 		} catch (Exception e) {
 			e.printStackTrace();
 			rollback(conn);
 			return 0;
 		} finally {
 			close(rs);
 			close(imgPs);
 			close(ps);
 			close(conn);
 			conn = null;
 		}
 	}

 	// 배송기사 목록 - 검색 + 상태 + 페이징
 	public ArrayList<DriverDTO> driverList(int page, int limit, String keyword, String status) {

 		PreparedStatement st = null;
 		ResultSet rs = null;

 		ArrayList<DriverDTO> driverList = new ArrayList<>();

 		try {
 			conn = getConnection();

 			if (conn == null) {
 				return driverList;
 			}

 			// null 방지
 			if (keyword == null) {
 				keyword = "";
 			}

 			if (status == null) {
 				status = "";
 			}

 			String sql = props.getProperty("driverList");

 			st = conn.prepareStatement(sql);

 			int index = 1;

 			/*
 			 * Mapper의 ? 순서
 			 *
 			 * 1. 기사명 검색 2. 연락처 검색 3. 상태 검색 4. 상태 전체 여부 확인 5. LIMIT 6. OFFSET
 			 */

 			// 기사명
 			st.setString(index++, "%" + keyword.trim() + "%");

 			// 연락처
 			st.setString(index++, "%" + keyword.trim() + "%");

 			// 선택한 상태
 			st.setString(index++, status.trim());

 			// 상태 전체인지 확인
 			st.setString(index++, status.trim());

 			// LIMIT
 			st.setInt(index++, limit);

 			// OFFSET
 			st.setInt(index++, (page - 1) * limit);

 			rs = st.executeQuery();

 			while (rs.next()) {

 				DriverDTO vo = new DriverDTO();

 				vo.setDriver_no(rs.getInt("DRIVER_NO"));
 				vo.setLogin_id(rs.getString("LOGIN_ID"));
 				vo.setPassword(rs.getString("PASSWORD"));
 				vo.setDriver_nm(rs.getString("DRIVER_NM"));
 				vo.setDriver_tel(rs.getString("DRIVER_TEL"));
 				vo.setSpot_code(rs.getString("SPOT_CODE"));
 				vo.setSpot_name(rs.getString("SPOT_NAME"));
 				vo.setDriver_status(rs.getString("DRIVER_STATUS"));
 				vo.setRegistered_at(rs.getString("REGISTERED_AT"));
 				vo.setRetired_at(rs.getString("RETIRED_AT"));

 				// 이미지
 				vo.setOriginal_img(rs.getString("ORIGINAL_IMG"));
 				vo.setSaved_name(rs.getString("SAVED_NAME"));
 				vo.setFile_path(rs.getString("FILE_PATH"));

 				driverList.add(vo);
 			}

 		} catch (Exception e) {
 			e.printStackTrace();

 		} finally {

 			close(rs);
 			close(st);
 			close(conn);
 			conn = null;
 		}

 		return driverList;
 	}

 	// 기존 코드 호환용
 	public ArrayList<DriverDTO> driverList(int page, int limit) {
 		return driverList(page, limit, "", "");
 	}

 	// 검색 조건을 적용한 전체 배송기사 목록 수
 	// 검색 + 상태 조건을 적용한 전체 배송기사 수
 	public int driverListCount(String keyword, String status) {

 		PreparedStatement st = null;
 		ResultSet rs = null;

 		int totalListCnt = 0;

 		try {

 			conn = getConnection();

 			if (conn == null) {
 				return 0;
 			}

 			// null 방지
 			if (keyword == null) {
 				keyword = "";
 			}

 			if (status == null) {
 				status = "";
 			}

 			String sql = props.getProperty("driverListCount");

 			st = conn.prepareStatement(sql);

 			int index = 1;

 			/*
 			 * Mapper의 ? 순서
 			 *
 			 * 1. 기사명 검색 2. 연락처 검색 3. 상태 검색 4. 상태 전체 여부 확인
 			 */

 			// 기사명
 			st.setString(index++, "%" + keyword.trim() + "%");

 			// 연락처
 			st.setString(index++, "%" + keyword.trim() + "%");

 			// 선택한 상태
 			st.setString(index++, status.trim());

 			// 상태 전체인지 확인
 			st.setString(index++, status.trim());

 			rs = st.executeQuery();

 			if (rs.next()) {
 				totalListCnt = rs.getInt(1);
 			}

 		} catch (Exception e) {


 			e.printStackTrace();

 		} finally {

 			close(rs);
 			close(st);
 			close(conn);
 			conn = null;
 		}

 		return totalListCnt;
 	}

 	// 기존 코드 호환용
 	public int getDriverListCount() {
 		return driverListCount("", "");
 	}

 	// 배송기사 1명 조회
 	public DriverDTO selectDriver(int driverNo) {
 		PreparedStatement ps = null;
 		ResultSet rs = null;
 		try {
 			conn = getConnection();
 			if (conn == null) {
 				return null;
 			}

 			ps = conn.prepareStatement(props.getProperty("selectDriver"));
 			ps.setInt(1, driverNo);
 			rs = ps.executeQuery();
 			if (rs.next())
 				return toDTO(rs);
 		} catch (Exception e) {
 			e.printStackTrace();
 		} finally {
 			close(rs);
 			close(ps);
 			close(conn);
 			conn = null;
 		}
 		return null;
 	}

 	// 기사 정보 수정 + (선택 시) 이미지 수정/등록을 하나의 트랜잭션으로 처리
 	public int driverUpdate(DriverDTO dto, boolean changePassword) {
 		PreparedStatement ps = null;
 		PreparedStatement imgUpdatePs = null;
 		PreparedStatement imgInsertPs = null;
 		int cnt = 0;

 		try {
 			conn = getConnection();
 			if (conn == null) {
 				return 0;
 			}
 			conn.setAutoCommit(false);

 			String key = changePassword ? "updateDriverPassword" : "updateDriver";
 			ps = conn.prepareStatement(props.getProperty(key));

 			int index = 1;
 			ps.setString(index++, dto.getLogin_id());
 			if (changePassword)
 				ps.setString(index++, dto.getPassword());
 			ps.setString(index++, dto.getDriver_nm());
 			ps.setString(index++, dto.getDriver_tel());
 			ps.setString(index++, dto.getSpot_code());
 			ps.setString(index++, dto.getDriver_status());
 			// retired_at IF 조건용
 			ps.setString(index++, dto.getDriver_status());
 			ps.setInt(index++, dto.getDriver_no());

 			cnt = ps.executeUpdate();
 			if (cnt == 0) {
 				rollback(conn);
 				return 0;
 			}

 			// 새 사진이 있으면 기존 사진이 있으면 UPDATE, 없으면 INSERT
 			if (dto.getSaved_name() != null && !dto.getSaved_name().isBlank()) {
 				imgUpdatePs = conn.prepareStatement(props.getProperty("updateDriverImage"));
 				imgUpdatePs.setString(1, dto.getOriginal_img());
 				imgUpdatePs.setString(2, dto.getSaved_name());
 				imgUpdatePs.setString(3, dto.getFile_path());
 				imgUpdatePs.setInt(4, dto.getDriver_no());

 				int imageCnt = imgUpdatePs.executeUpdate();
 				if (imageCnt == 0) {
 					imgInsertPs = conn.prepareStatement(props.getProperty("insertDriverImage"));
 					imgInsertPs.setInt(1, dto.getDriver_no());
 					imgInsertPs.setString(2, dto.getOriginal_img());
 					imgInsertPs.setString(3, dto.getSaved_name());
 					imgInsertPs.setString(4, dto.getFile_path());
 					imgInsertPs.executeUpdate();
 				}
 			}

 			commit(conn);
 			return cnt;

 		} catch (Exception e) {
 			e.printStackTrace();
 			rollback(conn);
 			return 0;
 		} finally {
 			close(imgInsertPs);
 			close(imgUpdatePs);
 			close(ps);
 			close(conn);
 			conn = null;
 		}
 	}

 	// 기존 코드 호환용: 이미지 정보만 단독 수정하는 메서드
 	public int driverUpdateImage(DriverDTO dto) {
 		PreparedStatement ps = null;
 		try {
 			conn = getConnection();
 			if (conn == null)
 				return 0;
 			ps = conn.prepareStatement(props.getProperty("updateDriverImage"));
 			ps.setString(1, dto.getOriginal_img());
 			ps.setString(2, dto.getSaved_name());
 			ps.setString(3, dto.getFile_path());
 			ps.setInt(4, dto.getDriver_no());
 			int cnt = ps.executeUpdate();
 			if (cnt > 0)
 				commit(conn);
 			else
 				rollback(conn);
 			return cnt;
 		} catch (Exception e) {
 			e.printStackTrace();
 			rollback(conn);
 			return 0;
 		} finally {
 			close(ps);
 			close(conn);
 			conn = null;
 		}
 	}

 	private DriverDTO toDTO(ResultSet rs) throws Exception {
 		DriverDTO dto = new DriverDTO();
 		dto.setDriver_no(rs.getInt("DRIVER_NO"));
 		dto.setLogin_id(rs.getString("LOGIN_ID"));
 		dto.setPassword(rs.getString("PASSWORD"));
 		dto.setDriver_nm(rs.getString("DRIVER_NM"));
 		dto.setDriver_tel(rs.getString("DRIVER_TEL"));
 		dto.setSpot_code(rs.getString("SPOT_CODE"));
 		dto.setSpot_name(rs.getString("SPOT_NAME"));
 		dto.setDriver_status(rs.getString("DRIVER_STATUS"));
 		dto.setRegistered_at(rs.getString("REGISTERED_AT"));
 		dto.setRetired_at(rs.getString("RETIRED_AT"));
 		dto.setOriginal_img(rs.getString("ORIGINAL_IMG"));
 		dto.setSaved_name(rs.getString("SAVED_NAME"));
 		dto.setFile_path(rs.getString("FILE_PATH"));
 		
 		//배송기사 화면에서 사용할 값
 		dto.setDriverCode(String.valueOf(rs.getInt("DRIVER_NO")));
 		dto.setDriverName(rs.getString("DRIVER_NM"));
 		dto.setRecipientPhone(rs.getString("DRIVER_TEL"));
 		return dto;
 	}

 	// 배송기사 삭제 + C:/upload/driver 실제 이미지 삭제
 	public int driverDelete(int driverNo) {

 		PreparedStatement imageInfoPs = null;
 		PreparedStatement imgPs = null;
 		PreparedStatement driverPs = null;
 		ResultSet imageRs = null;

 		ArrayList<String> savedNames = new ArrayList<>();

 		int cnt = 0;

 		try {

 			conn = getConnection();

 			if (conn == null) {


 				return 0;
 			}

 			conn.setAutoCommit(false);

 			/*
 			 * 1. 삭제 전에 해당 기사의 실제 저장 파일명을 조회 DB에서 imgfile을 삭제하기 전에 파일명을 먼저 가져와야 함
 			 */

 			imageInfoPs = conn.prepareStatement(props.getProperty("selectDriverImageFiles"));

 			imageInfoPs.setInt(1, driverNo);

 			imageRs = imageInfoPs.executeQuery();

 			while (imageRs.next()) {

 				String savedName = imageRs.getString("SAVED_NAME");

 				if (savedName != null && !savedName.isBlank()) {

 					savedNames.add(savedName);
 				}

 			}

 			/*
 			 * 2. DB의 이미지 정보 삭제
 			 */

 			imgPs = conn.prepareStatement(props.getProperty("deleteDriverImage"));

 			imgPs.setInt(1, driverNo);

 			imgPs.executeUpdate();

 			/*
 			 * 3. 배송기사 정보 삭제
 			 */

 			driverPs = conn.prepareStatement(props.getProperty("deleteDriver"));

 			driverPs.setInt(1, driverNo);

 			cnt = driverPs.executeUpdate();

 			/*
 			 * 기사 삭제 실패
 			 */

 			if (cnt == 0) {

 				rollback(conn);

 				return 0;
 			}

 			/*
 			 * 4. DB 삭제 성공
 			 */

 			commit(conn);

 			/*
 			 * 5. DB 커밋이 성공한 뒤 실제 이미지 파일 삭제 C:/upload/driver/파일명
 			 */

 			File uploadDir = new File("C:/upload/driver");

 			for (String savedName : savedNames) {

 				File imageFile = new File(uploadDir, savedName);

 				if (imageFile.exists()) {

 					boolean deleted = imageFile.delete();


 				}

 			}

 			return cnt;

 		} catch (Exception e) {


 			e.printStackTrace();

 			rollback(conn);

 			return 0;

 		} finally {

 			close(imageRs);

 			close(imageInfoPs);

 			close(imgPs);

 			close(driverPs);

 			close(conn);

 			conn = null;

 		}
 	}

 	// 아이디 중복값 체크
 	public boolean checkLoginId(String loginId) {
 		PreparedStatement pstmt = null;
 		ResultSet rs = null;
 		try {

 			// DB 연결
 			conn = getConnection();
 			if (conn == null) {
 				return false;
 			}

 			String sql = props.getProperty("checkLoginId");
 			pstmt = conn.prepareStatement(sql);
 			pstmt.setString(1, loginId);
 			rs = pstmt.executeQuery();

 			if (rs.next()) {
 				return rs.getInt(1) > 0;
 			}

 		} catch (SQLException e) {
 			e.printStackTrace();

 		} finally {

 			close(rs);
 			close(pstmt);
 			close(conn);
 		}
 		return false;
 	}
 	
 	public int driverTotalCount() {

 	    PreparedStatement ps = null;
 	    ResultSet rs = null;

 	    int count = 0;

 	    try {
 	        conn = getConnection();

 	        if (conn == null) {
 	            return 0;
 	        }

 	        String sql = props.getProperty("driverTotalCount");

 	        ps = conn.prepareStatement(sql);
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
 	        conn = null;
 	    }

 	    return count;
 	}
 	
 	//getTodayDeliveries, getDetail메소드를 DeliveryDAO로 옮김
 	
 	//추가
  	public String selectOneDriverImage(int driverNo) {
  		PreparedStatement ps = null;
  		ResultSet rs = null;
  		String savedName = null;
  		ArrayList<String> savedNames = new ArrayList<>();

  		int cnt = 0;
  		try {
  			conn = getConnection();

  			ps = conn.prepareStatement(props.getProperty("selectDriverImageFiles"));
  			ps.setInt(1, driverNo);
  			rs = ps.executeQuery();
  			if(rs.next()) {
  				savedName = rs.getString("SAVED_NAME");
  			}
  		} catch (Exception e) {
 	        e.printStackTrace();
  		}finally {
 	        close(rs);
 	        close(ps);
 	        close(conn);
 	        conn = null;
  		}
  		return savedName;
  	}
  	
  	
  	// 지점별 배송기사 데이터 가져오기
  	public JSONArray spotDriverList(String spot_code){
  		JSONArray  driverIdList = new JSONArray();
  		
  		PreparedStatement ps = null;
  		ResultSet rs = null;

  		int cnt = 0;
  		try {
  			conn = getConnection();

  			ps = conn.prepareStatement("SELECT L.LOGIN_ID, L.DRIVER_NM FROM driver_list L  JOIN spot S ON L.SPOT_CODE = S.spot_code WHERE S.spot_code = ?");
  			ps.setString(1, spot_code);
  			rs = ps.executeQuery();
  			while(rs.next()) {
  				JSONArray oneDriver = new JSONArray();
  				oneDriver.add( rs.getString("LOGIN_ID") );
  				oneDriver.add( rs.getString("DRIVER_NM") );
  				driverIdList.add( oneDriver );
  			}
  		} catch (Exception e) {
 	        e.printStackTrace();
  		}finally {
 	        close(rs);
 	        close(ps);
 	        close(conn);
 	        conn = null;
  		}
  		
  		return driverIdList;
  	}
  	

}