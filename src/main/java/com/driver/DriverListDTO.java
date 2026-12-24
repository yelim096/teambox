package com.driver;

public class DriverListDTO {
    private Integer driver_no; // 배송기사 관리번호
    private String login_id; // 아이디
	private String password; // 비밀번호
	private String driver_nm; // 기사명
	private String driver_tel; // 연락처
	private String driver_status; // 기사상태
	private String registered_at; // 등록일
	private String retired_at; // 퇴사일
	private String SPOT_CODE;
	
	public Integer getDriver_no() {
		return driver_no;
	}
	public void setDriver_no(Integer driver_no) {
		this.driver_no = driver_no;
	}
	public String getLogin_id() {
		return login_id;
	}
	public void setLogin_Id(String login_id) {
		this.login_id = login_id;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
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
	public String getSPOT_CODE() {
		return SPOT_CODE;
	}
	public void setSPOT_CODE(String sPOT_CODE) {
		SPOT_CODE = sPOT_CODE;
	}
	
	@Override
	public String toString() {
		return "DriverListDTO [driver_no=" + driver_no + ", login_id=" + login_id + ", password=" + password
				+ ", driver_nm=" + driver_nm + ", driver_tel=" + driver_tel + ", driver_status=" + driver_status
				+ ", registered_at=" + registered_at + ", retired_at=" + retired_at + ", SPOT_CODE=" + SPOT_CODE + "]";
	}
    
}