<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>배송 목록</title>
<%@ include file="/../common/header.jsp"%>
<link rel="stylesheet"
	href="https://fonts.googleapis.com/css2?family=Material+Symbols+Rounded:opsz,wght,FILL,GRAD@20..48,400,0,0">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/delivery/deliverylist.css">
<style>
/* 배송 목록 전용 테이블 컬럼 너비 조정 */
.delivery-table .col-id { width: 6%; }
.delivery-table .col-status { width: 9%; }
.delivery-table .col-tr-num { width: 11%; }
.delivery-table .col-snd-nm { width: 9%; }
.delivery-table .col-snd-tel { width: 11%; }
.delivery-table .col-rcv-nm { width: 9%; }
.delivery-table .col-rcv-tel { width: 11%; }
.delivery-table .col-address { width: 24%; }
.delivery-table .col-mgr { width: 10%; }

.search-area {
	padding: 20px 24px;
	background: #fafbfc;
	border-bottom: 1px solid #e5e7eb;
}

.search-form {
	width: 100%;
	display: flex;
	align-items: flex-end;
	gap: 10px;
	flex-wrap: wrap;
}

.search-item {
	display: flex;
	flex-direction: column;
	gap: 6px;
}

.search-item label {
	color: #6b7280;
	font-size: 12px;
	font-weight: 600;
}

.search-item input,
.search-item select {
	height: 38px;
	padding: 0 11px;
	background: #ffffff;
	border: 1px solid #d1d5db;
	border-radius: 6px;
	color: #374151;
	font-size: 13px;
	outline: none;
}
.search-item input {
	width: 280px;
}

.search-item select {
	width: 140px;
}

.search-item input::placeholder {
	color: #9ca3af;
}
.search-item input:focus,
.search-item select:focus {
	border-color: #2471E6;
	box-shadow: 0 0 0 3px rgba(36, 113, 230, 0.08);
}
.search-button {
	height: 38px;
	padding: 0 17px;
	background: #2471E6;
	border: 1px solid #2471E6;
	border-radius: 6px;
	color: #ffffff;
	font-size: 13px;
	font-weight: 600;
}
.search-button:hover {
	background: #1d63cd;
	border-color: #1d63cd;
}
.reset-button {
	height: 38px;
	padding: 0 15px;
	background: #ffffff;
	border: 1px solid #d1d5db;
	border-radius: 6px;
	color: #6b7280;
	font-size: 13px;
	font-weight: 500;
}
.reset-button:hover {
	background: #f9fafb;
	color: #374151;
}

@media (max-width: 750px) {
	.search-item input {
	    width: 100%;
	}
}
</style>
</head>
<body>
	<main class="wrap">
		<!-- 페이지 헤더 -->
		<div class="page-head">
			<div class="page-title">
				<h1>배송 관리</h1>
				<p>등록된 배송 정보를 확인하고 관리합니다.</p>
			</div>
		</div>
		<!-- 카드 영역 -->
		<section class="card">
			<div class="card-head">
				<div>
					<h2>배송 목록</h2>
				</div>
			</div>
				<!-- 검색  -->
			<div class="search-area">
				<form method="get"
					action="/DeliverySearch.delivery" class="search-form">

					<div class="search-item">
						<label for="keyword"> 검색 </label> <input type="text" id="keyword"
							name="keyword" value="${param.keyword}"
							placeholder="운송장번호 검색">
					</div>

					<button type="submit" class="search-button">검색</button>

					<button type="button" class="reset-button"
						onclick="location.href='${pageContext.request.contextPath}/DeliveryList.delivery'">초기화</button>
				</form>
			</div>
		
			<!-- 테이블 영역 -->
			<div class="table-wrap">
				<table class="spot-table delivery-table">
					<colgroup>
						<col class="col-id">
						<col class="col-status">
						<col class="col-tr-num">
						<col class="col-snd-nm">
						<col class="col-snd-tel">
						<col class="col-rcv-nm">
						<col class="col-rcv-tel">
						<col class="col-address">
						<col class="col-mgr">
					</colgroup>
					<thead>
						<tr>
							<th>번호</th>
							<th>배송상태</th>
							<th>송장번호</th>
							<th>보내는 사람</th>
							<th>주문자 연락처</th>
							<th>수취인명</th>
							<th>수취인 연락처</th>
							<th>수취인 주소</th>
							<th>담당자ID</th>
						</tr>
					</thead>
					<tbody>
						<c:choose>
							<c:when test="${deliveryList.size() > 0}">
								<c:forEach items="${ deliveryList }" var="delivery">
									<tr class="click-row" onclick="oneDelivery('${delivery.did}')">
										<td class="code-cell">${delivery.did }</td>
										<td>
											<span class="badge ${delivery.statuses == '배송완료' ? 'badge-use' : 'badge-stop'}">
												${delivery.statuses }
											</span>
										</td>
										<td class="name-cell">${delivery.tr_num }</td>
										<td>${delivery.snd_nm }</td>
										<td class="date-cell">${delivery.snd_tel }</td>
										<td class="name-cell">${delivery.rcv_nm }</td>
										<td class="date-cell">${delivery.rcv_tel }</td>
										<td class="address-cell" title="${delivery.address}">${delivery.address }</td>
										<td>${delivery.mgr }</td>
									</tr>
								</c:forEach>
							</c:when>
							<c:otherwise>
								<tr>
									<td colspan="9" class="empty">
										<span class="material-symbols-rounded">inbox</span>
										<p>배송 목록이 존재하지 않습니다.</p>
									</td>
								</tr>
							</c:otherwise>
						</c:choose>
					</tbody>
				</table>
			</div>

			<!-- 페이지네이션 영역 -->
			<div class="pagination" id="pageList">
				<c:choose>
					<c:when test="${pageInfo.page <= 1}">
						<span class="page-btn arrow"><</span>
					</c:when>
					<c:otherwise>
						<a class="page-btn arrow"
							href="DeliveryList.delivery?page=${pageInfo.page-1}"><</a>
					</c:otherwise>
				</c:choose>

				<c:forEach var="a" begin="${pageInfo.startPage }"
					end="${pageInfo.endPage }" step="1">
					<c:choose>
						<c:when test="${a == pageInfo.page }">
							<span class="page-btn active">${a}</span>
						</c:when>
						<c:otherwise>
							<a class="page-btn" href="DeliveryList.delivery?page=${a}">${a}</a>
						</c:otherwise>
					</c:choose>
				</c:forEach>

				<c:choose>
					<c:when test="${pageInfo.page== pageInfo.maxPage}">
						<span class="page-btn arrow">></span>
					</c:when>
					<c:otherwise>
						<a class="page-btn arrow" href="DeliveryList.delivery?page=${pageInfo.page+1}">></a>
					</c:otherwise>
				</c:choose>
			</div>
		</section>
	</main>

	<script>
	function oneDelivery(dId) {
		location.href = "delivery_detail.delivery?did=" + dId;
	}

	// 전화번호 하이픈 자동 포맷팅
	document.addEventListener("DOMContentLoaded", function() {
		document.querySelectorAll(".date-cell").forEach(function(td) {
			let num = td.textContent.trim().replace(/[^0-9]/g, '');
			if (num.length === 11) {
				td.textContent = num.replace(/(\d{3})(\d{4})(\d{4})/, '$1-$2-$3');
			} else if (num.length === 10) {
				td.textContent = num.replace(/(\d{3})(\d{3})(\d{4})/, '$1-$2-$3');
			}
		});
	});
</script>
<%@ include file="/../common/footer.jsp"%>
</body>
</html>