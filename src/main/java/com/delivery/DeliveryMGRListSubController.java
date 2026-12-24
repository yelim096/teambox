package com.delivery;

import org.json.simple.JSONArray;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;

public class DeliveryMGRListSubController implements DeliveryInterface {

	@Override
	public String execute(DeliveryDTO dto, DeliveryHistoryDTO vo, HttpServletRequest request) {
		ServletContext context = request.getServletContext();

		DeliverySVC svc = new DeliverySVC(context);
		JSONArray mgrList = svc.mgrList();
		request.setAttribute("jsonData", mgrList);
		
		return null;
	}

}
