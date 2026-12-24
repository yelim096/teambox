<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>teamBox - 배송 상세 정보</title>

<%@ include file="/common/driver_header.jsp"%>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/driver/detail.css">
</head>
<body>
	<div class="detail-wrap">
		<!-- 페이지 제목 -->
		<div class="page-head">
			<div class="page-title">
				<h1>배송 상세 정보</h1>
				<p>배송 정보와 고객 정보를 확인하고 배송 상태를 변경할 수 있습니다.</p>
			</div>

			<button type="button" class="btn-back"
				onclick="location.href='${pageContext.request.contextPath}/DeliveryOneDriverList.driver'">
				← 목록으로</button>
		</div>
		<div class="detail-card">

			<!-- 배송 정보 -->
			<div class="section">

				<div class="section-head">
					<div class="section-title">배송 정보</div>

					<c:choose>
						<c:when test="${delivery.get(0).statuses == '배송준비중'}">
							<span class="status-badge status-ready"> 배송준비중 </span>
						</c:when>

						<c:when test="${delivery.get(0).statuses == '배송중'}">
							<span class="status-badge status-ing"> 배송중 </span>
						</c:when>

						<c:when test="${delivery.get(0).statuses == '배송완료'}">
							<span class="status-badge status-done"> 배송완료 </span>
						</c:when>

						<c:otherwise>
							<span class="status-badge"> ${delivery.get(0).statuses} </span>
						</c:otherwise>
					</c:choose>
				</div>
				<div class="info-list">
					<div class="info-row">
						<div class="info-label">운송장 번호</div>
						<div class="info-value tracking-number">
							#${delivery.get(0).tr_num}</div>
					</div>
					<div class="info-row">
						<div class="info-label">배정 기사</div>
						<div class="info-value">${delivery.get(1).driver_nm}
							&nbsp;(${delivery.get(1).login_id})</div>
					</div>
					<div class="info-row">
						<div class="info-label">출발 일시</div>
						<div class="info-value">${delivery.get(3).dt}</div>
					</div>
				</div>


			<!-- 고객 정보 -->
			<div class="section">

				<div class="section-head">
					<div class="section-title">고객 정보</div>
				</div>

				<div class="info-list">

					<div class="info-row">
						<div class="info-label">수령인</div>
						<div class="info-value">${delivery.get(0).rcv_nm}</div>
					</div>

					<div class="info-row">
						<div class="info-label">연락처</div>
						<div class="info-value">${delivery.get(0).rcv_tel}</div>
					</div>

					<div class="info-row">
						<div class="info-label">배송지 주소</div>
						<div class="info-value address-value">
							${delivery.get(0).address}</div>
					</div>
				</div>
			</div>
		</div>

		<!-- 하단 목록 버튼 -->
		<div class="bottom-area">
			<button type="button" class="list-btn"
				onclick="location.href='${pageContext.request.contextPath}/DeliveryOneDriverList.driver'">
				목록으로 돌아가기</button>
		</div>
	</div>
</div>
	<%@ include file="/common/footer.jsp"%>
</body>
</html>