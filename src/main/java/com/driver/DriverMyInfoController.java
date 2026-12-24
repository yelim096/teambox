package com.driver;

import java.io.File;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class DriverMyInfoController implements DriverInterface {

	@Override
	public String execute(HttpServletRequest request, DriverDTO dto) throws ServletException, IOException {

		HttpSession session = request.getSession();
		Integer driverNo = (Integer) session.getAttribute("driverNo");

		if (driverNo == null) {
			return "redirect:/login.jsp";
		}

		DriverService svc = new DriverService(request.getServletContext());
		DriverDTO oldDriver = svc.selectDriver(driverNo);

		if (oldDriver == null) {
			return "redirect:/login.jsp";
		}

		if (request.getMethod().equalsIgnoreCase("GET")) {
			request.setAttribute("driver", oldDriver);
			return "/driver/drivermyinfo";
		}

		dto.setDriver_no(driverNo);
		dto.setLogin_id(oldDriver.getLogin_id());
		dto.setSpot_code(oldDriver.getSpot_code());
		dto.setDriver_status(oldDriver.getDriver_status());

		if (dto.getDriver_nm() == null || dto.getDriver_nm().trim().equals("")) {
			dto.setDriver_nm(oldDriver.getDriver_nm());
		}

		if (dto.getDriver_tel() == null || dto.getDriver_tel().trim().equals("")) {
			dto.setDriver_tel(oldDriver.getDriver_tel());
		}

		boolean changePassword = dto.getPassword() != null && !dto.getPassword().trim().equals("");
		
		// 업데이트 전 변경 전 파일 이름 가져오기
		String old_imgFileName = svc.selectOneDriverImage(driverNo);
		
		// 업데이트 로직
		int result = svc.driverUpdate(dto, changePassword);
		
		if (result > 0) {
			String new_imgFileName = svc.selectOneDriverImage(driverNo);
			if(old_imgFileName != null && !new_imgFileName.equals(old_imgFileName)) {
				File file = new File("c:/upload/driver/"+old_imgFileName);
				file.delete();
			}
			
			oldDriver = svc.selectDriver(driverNo);
			session.setAttribute("loginName", oldDriver.getDriver_nm());
		}else {
			request.setAttribute("msg", "정보 수정에 실패했습니다.");
		}
		request.setAttribute("driver", oldDriver);

		return "/driver/drivermyinfo";
	}
}