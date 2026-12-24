package com.delivery;

import jakarta.servlet.http.HttpServletRequest;

public interface DeliveryInterface {

		public abstract String execute(DeliveryDTO dto, DeliveryHistoryDTO vo , HttpServletRequest request);
	
}
