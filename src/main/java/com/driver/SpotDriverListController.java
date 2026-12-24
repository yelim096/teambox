package com.driver;

import java.io.IOException;

import org.json.simple.JSONArray;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

public class SpotDriverListController implements DriverInterface {

	@Override
	public String execute(HttpServletRequest request, DriverDTO dto) throws ServletException, IOException {
		String spot_code = request.getParameter("spot_code");
		
		DriverService driverservice = new DriverService();
		JSONArray spotDriverList = driverservice.spotDriverList(spot_code);
		return  "json:"+spotDriverList.toString();
	}

}
