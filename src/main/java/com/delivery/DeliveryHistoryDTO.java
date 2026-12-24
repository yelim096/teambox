package com.delivery;

public class DeliveryHistoryDTO {
	private int id; // 이력 번호
	private int did; // 배송 번호
	private String statuses; // 배송상태
	private String dt; // 일시
	private String login_id; // 배송기사 아이디 
	private String branch; // 지점
	private String driver_nm; // 배송기사 이름

	// 지점별 배송 현황 (없는 컬럼)
	private int readyCount;
	private int ingCount;
	private int completeCount;
	private int totalCount;
	private int productReadyCount;
	private int maxId;
	private int cnt; // 주문번호당 이력 갯수
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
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
	public String getDt() {
		return dt;
	}
	public void setDt(String dt) {
		this.dt = dt;
	}
	public String getLogin_id() {
		return login_id;
	}
	public void setLogin_id(String login_id) {
		this.login_id = login_id;
	}
	public String getBranch() {
		return branch;
	}
	public void setBranch(String branch) {
		this.branch = branch;
	}
	
	public String getDriver_nm() {
		return driver_nm;
	}
	public void setDriver_nm(String driver_nm) {
		this.driver_nm = driver_nm;
	}

	// 지점별 배송 현황

	public int getReadyCount() {
		return readyCount;
	}

	public void setReadyCount(int readyCount) {
		this.readyCount = readyCount;
	}

	public int getIngCount() {
		return ingCount;
	}

	public void setIngCount(int ingCount) {
		this.ingCount = ingCount;
	}

	public int getCompleteCount() {
		return completeCount;
	}

	public void setCompleteCount(int completeCount) {
		this.completeCount = completeCount;
	}

	public int getTotalCount() {
		return totalCount;
	}

	public void setTotalCount(int totalCount) {
		this.totalCount = totalCount;
	}
	
	public int getProductReadyCount() {
	    return productReadyCount;
	}

	public void setProductReadyCount(int productReadyCount) {
	    this.productReadyCount = productReadyCount;
	}
	
	public int getMaxId() {
		return maxId;
	}
	public void setMaxId(int maxId) {
		this.maxId = maxId;
	}
	public int getCnt() {
		return cnt;
	}
	public void setCnt(int cnt) {
		this.cnt = cnt;
	}
	@Override
	public String toString() {
		return "DeliveryHistoryDTO [id=" + id + ", did=" + did + ", statuses=" + statuses + ", dt=" + dt + ", login_id="
				+ login_id + ", branch=" + branch + ", driver_nm=" + driver_nm + ", readyCount=" + readyCount
				+ ", ingCount=" + ingCount + ", completeCount=" + completeCount + ", totalCount=" + totalCount
				+ ", productReadyCount=" + productReadyCount + ", maxId=" + maxId + ", cnt=" + cnt + "]";
	}
	
}
