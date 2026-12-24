package com.spot;

public class SpotDTO {

	private int sid;
	private String spotCode;
	private String spotName;
	private String manager;
	private String phone;
	private String address;
	private String regDate;
	private String status;
	private String memo;
	
	//테이블에 없는 필드
	private String old_spotCode;
	
	public int getSid() {
		return sid;
	}

	public void setSid(int sid) {
		this.sid = sid;
	}

	public String getSpotCode() {
		return spotCode;
	}

	public void setSpotCode(String spotCode) {
		this.spotCode = spotCode;
	}

	public String getSpotName() {
		return spotName;
	}

	public void setSpotName(String spotName) {
		this.spotName = spotName;
	}

	public String getManager() {
		return manager;
	}

	public void setManager(String manager) {
		this.manager = manager;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getRegDate() {
		return regDate;
	}

	public void setRegDate(String regDate) {
		this.regDate = regDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}
	
	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}
	

	public String getOld_spotCode() {
		return old_spotCode;
	}

	public void setOld_spotCode(String old_spotCode) {
		this.old_spotCode = old_spotCode;
	}

	@Override
	public String toString() {
		return "SpotDTO [sid=" + sid + ", spotCode=" + spotCode + ", spotName=" + spotName + ", manager=" + manager
				+ ", phone=" + phone + ", address=" + address + ", regDate=" + regDate + ", status=" + status
				+ ", memo=" + memo + ", old_spotCode=" + old_spotCode + "]";
	}
	
}