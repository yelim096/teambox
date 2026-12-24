package com.driver;

import java.util.List;

public class DriverDTO {
    private String loginId;         
    private String trackingNo;      
    private String recipientName;   
    private String recipientPhone;  
    private String address;         
    private String status;          
    private String mgr;             
    private String dispatchDate;    
    private String driverName;      
    private String driverCode;      
    private String driverPhone;     
    private List<?> itemList;       
    private String deliveryMessage; 

    public DriverDTO() {}

    public DriverDTO(String loginId, String driverName, String driverCode, String driverPhone) {
        this.loginId = loginId;
        this.mgr = loginId;
        this.driverName = driverName;
        this.driverCode = driverCode;
        this.driverPhone = driverPhone;
    }
    
    
    private int driver_no;
	private String login_id;
	private String password;
	private String password_confirm;
	private String driver_nm;
	private String driver_tel;
	private String spot_code;
	private String spot_name;
	private String driver_status;
	private String registered_at;
	private String retired_at;

	// imgfile 정보
	private String original_img;
	private String saved_name;
	private String file_path;


    public String getTrackingNo() { return trackingNo; }
    public void setTrackingNo(String trackingNo) { this.trackingNo = trackingNo; }

    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }

    public String getRecipientPhone() { return recipientPhone; }
    public void setRecipientPhone(String recipientPhone) { this.recipientPhone = recipientPhone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMgr() { return mgr; }
    public void setMgr(String mgr) { this.mgr = mgr; }

    public String getDispatchDate() { return dispatchDate; }
    public void setDispatchDate(String dispatchDate) { this.dispatchDate = dispatchDate; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getDriverCode() { return driverCode; }
    public void setDriverCode(String driverCode) { this.driverCode = driverCode; }

    public String getDriverPhone() { return driverPhone; }
    public void setDriverPhone(String driverPhone) { this.driverPhone = driverPhone; }

    public List<?> getItemList() { return itemList; }
    public void setItemList(List<?> itemList) { this.itemList = itemList; }

    public String getDeliveryMessage() { return deliveryMessage; }
    public void setDeliveryMessage(String deliveryMessage) { this.deliveryMessage = deliveryMessage; }
    public int getDriver_no() {
		return driver_no;
	}

	public void setDriver_no(int driver_no) {
		this.driver_no = driver_no;
	}

	public String getLogin_id() {
		return login_id;
	}

	public void setLogin_id(String login_id) {
		this.login_id = login_id;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPassword_confirm() {
		return password_confirm;
	}

	public void setPassword_confirm(String password_confirm) {
		this.password_confirm = password_confirm;
	}

	public String getDriver_nm() {
		return driver_nm;
	}

	public void setDriver_nm(String driver_nm) {
		this.driver_nm = driver_nm;
	}

	public String getDriver_tel() {
		return driver_tel;
	}

	public void setDriver_tel(String driver_tel) {
		this.driver_tel = driver_tel;
	}

	public String getSpot_code() {
		return spot_code;
	}

	public void setSpot_code(String spot_code) {
		this.spot_code = spot_code;
	}

	public String getSpot_name() {
		return spot_name;
	}

	public void setSpot_name(String spot_name) {
		this.spot_name = spot_name;
	}

	public String getDriver_status() {
		return driver_status;
	}

	public void setDriver_status(String driver_status) {
		this.driver_status = driver_status;
	}

	public String getRegistered_at() {
		return registered_at;
	}

	public void setRegistered_at(String registered_at) {
		this.registered_at = registered_at;
	}

	public String getRetired_at() {
		return retired_at;
	}

	public void setRetired_at(String retired_at) {
		this.retired_at = retired_at;
	}

	public String getOriginal_img() {
		return original_img;
	}

	public void setOriginal_img(String original_img) {
		this.original_img = original_img;
	}

	public String getSaved_name() {
		return saved_name;
	}

	public void setSaved_name(String saved_name) {
		this.saved_name = saved_name;
	}

	public String getFile_path() {
		return file_path;
	}

	public void setFile_path(String file_path) {
		this.file_path = file_path;
	}

	@Override
	public String toString() {
		return "DriverDTO [driver_no=" + driver_no + ", login_id=" + login_id + ", password=" + password
				+ ", driver_nm=" + driver_nm + ", driver_tel=" + driver_tel + ", spot_code=" + spot_code + ", spot_name=" + spot_name + ", driver_status=" + driver_status
				+ ", registered_at=" + registered_at + ", retired_at=" + retired_at + ", original_img=" + original_img
				+ ", saved_name=" + saved_name + ", file_path=" + file_path + "]";
	}

    
}