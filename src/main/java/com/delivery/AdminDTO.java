package com.delivery;

public class AdminDTO {

	private String admin_no;
	private String login_id;
	private String password;
	private String admin_nm;
	private String admin_tel;
	private String admin_status;
	private String registered_at;
	private String retired_at;
	public String getAdmin_no() {
		return admin_no;
	}
	public void setAdmin_no(String admin_no) {
		this.admin_no = admin_no;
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
	public String getAdmin_nm() {
		return admin_nm;
	}
	public void setAdmin_nm(String admin_nm) {
		this.admin_nm = admin_nm;
	}
	public String getAdmin_tel() {
		return admin_tel;
	}
	public void setAdmin_tel(String admin_tel) {
		this.admin_tel = admin_tel;
	}
	public String getAdmin_status() {
		return admin_status;
	}
	public void setAdmin_status(String admin_status) {
		this.admin_status = admin_status;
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
	
	@Override
	public String toString() {
		return "AdminDTO [admin_no=" + admin_no + ", login_id=" + login_id + ", password=" + password + ", admin_nm="
				+ admin_nm + ", admin_tel=" + admin_tel + ", admin_status=" + admin_status + ", registered_at="
				+ registered_at + ", retired_at=" + retired_at + "]";
	}
	
}
