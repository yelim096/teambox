package com.delivery;

public class DeliveryDTO {
	private int did; // 배송 번호
	private String statuses; // 배송상태
	private long tr_num; // 송장번호
	private String snd_nm; // 주문자명
	private String snd_tel; // 주문자 연락처
	private String rcv_nm; // 수취인명
	private String rcv_tel; // 수취인 연락처
	private String address; // 수취인 주소
	private String mgr; // 담당자
	
	
	public int getDid() {
		return did;
	}
	public void setDid(int did) {
		this.did = did;
	}
	public String getStatuses() {
		return statuses;
	}
	public void setStatuses(String statuses) {
		this.statuses = statuses;
	}
	public long getTr_num() {
		return tr_num;
	}
	public void setTr_num(long tr_num) {
		this.tr_num = tr_num;
	}
	public String getSnd_nm() {
		return snd_nm;
	}
	public void setSnd_nm(String snd_nm) {
		this.snd_nm = snd_nm;
	}
	public String getSnd_tel() {
		return snd_tel;
	}
	public void setSnd_tel(String snd_tel) {
		this.snd_tel = snd_tel;
	}
	public String getRcv_nm() {
		return rcv_nm;
	}
	public void setRcv_nm(String rcv_nm) {
		this.rcv_nm = rcv_nm;
	}
	public String getRcv_tel() {
		return rcv_tel;
	}
	public void setRcv_tel(String rcv_tel) {
		this.rcv_tel = rcv_tel;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getMgr() {
		return mgr;
	}
	public void setMgr(String mgr) {
		this.mgr = mgr;
	}
	@Override
	public String toString() {
		return "DeliveryDTO [did=" + did + ", statuses=" + statuses + ", tr_num=" + tr_num + ", snd_nm=" + snd_nm
				+ ", snd_tel=" + snd_tel + ", rcv_nm=" + rcv_nm + ", rcv_tel=" + rcv_tel + ", address=" + address
				+ ", mgr=" + mgr + "]";
	}
	
}
