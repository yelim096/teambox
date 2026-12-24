<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
	<%@ page import="java.time.LocalDate"%>
<%@ page import="java.time.format.DateTimeFormatter"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%
LocalDate today = LocalDate.now();

String[] days = {"월", "화", "수", "목", "금", "토", "일"};

String todayDate = today.format(DateTimeFormatter.ofPattern("yyyy.MM.dd")) + " ("
		+ days[today.getDayOfWeek().getValue() - 1] + ")";
%>

<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">

<!-- 모바일 반응형에서 가장 중요 -->
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>team Box - 대시보드</title>
	<!-- 공통 배송기사 헤더 -->
	<%@ include file="/common/driver_header.jsp"%>
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/driver/index.css">
</head>
<body>

	<div class="container">
		<!-- 환영 메시지 -->
		<div class="welcome-box">
			<h2>안녕하세요, ${loginDriver.driver_nm} 기사님!</h2>
			<p>오늘도 안전 운전으로 고객님께 행복을 전달해주세요.</p>
		</div>
		<div class="date-display">
			<%=todayDate%>
		</div>
		<!-- 배송 현황 -->
		<div class="card-grid">

			<div class="card">
				<div class="title">오늘 배송 건수</div>
				<div class="value">${totalCount}건</div>
			</div>

			<div class="card">
				<div class="title">배송 준비</div>
				<div class="value orange">${readyCount}건</div>
			</div>

			<div class="card">
				<div class="title">배송 중</div>
				<div class="value blue">${ingCount}건</div>
			</div>

			<div class="card">
				<div class="title">배송 완료</div>
				<div class="value green">${doneCount}건</div>
			</div>
		</div>

		<!-- 공지사항 + 배송목록 -->
		<div class="main-grid">
			<!-- 공지사항 -->
			<div class="section-box">

				<div class="section-box-header">
					<h3>공지사항</h3>

					<a href="${pageContext.request.contextPath}/driver/notice_list"
						class="more-link"> 전체보기 &gt; </a>
				</div>

				<ul class="notice-list">
					<c:choose>
						<c:when test="${empty noticeList}">
							<li><span class="notice-empty"> 등록된 공지사항이 없습니다. </span></li>
						</c:when>

						<c:otherwise>

							<c:forEach var="notice" items="${noticeList}">
								<li><a
									href="${pageContext.request.contextPath}/driver/notice_detail?nid=${notice.nid}"
									class="notice-title"> · ${notice.title} </a> <span
									class="notice-date"> ${notice.createday} </span></li>
							</c:forEach>
						</c:otherwise>
					</c:choose>
				</ul>
			</div>
			<!-- 배송 목록 프리뷰 -->
			<div class="section-box">

				<div class="section-box-header">
					<h3>배송목록 프리뷰</h3>

					<a
						href="${pageContext.request.contextPath}/DeliveryOneDriverList.driver"
						class="more-link"> 전체 목록 자세히 보기 &gt; </a>
				</div>

				<div class="delivery-preview-wrap">

					<table>
						<thead>
							<tr>
								<th>No.</th>
								<th>운송장 번호</th>
								<th>받는 사람</th>
								<th>배송지</th>
								<th>상태</th>
								<th>작업</th>
							</tr>
						</thead>
						<tbody>
							<c:choose>
								<c:when test="${empty deliveryList}">
									<tr>
										<td colspan="6" style="padding: 20px; color: #777;">배송
											목록이 없습니다.</td>
									</tr>
								</c:when>
								<c:otherwise>

									<c:forEach var="item" items="${deliveryList}"
										varStatus="status">

										<tr>
											<td>${status.count}</td>

											<!-- item[0]이 DeliveryDTO이므로 필드명을 대소문자 및 구조에 맞게 접근 -->
											<td>${item[0].tr_num}</td>

											<td>${item[0].rcv_nm}</td>

											<td
												style="text-align: left; max-width: 150px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">
												${item[0].address}</td>

											<td><span
												class="status-badge ${item[0].statuses == '배송완료' ? 'done' : 'ing'}">
													${item[0].statuses} </span></td>

											<td><a
												href="${pageContext.request.contextPath}/DeliveryOneDriverDetail.driver?trackingNo=${item[0].tr_num}"
												class="btn-action"> 상세 보기 </a></td>
										</tr>
									</c:forEach>
								</c:otherwise>
							</c:choose>
						</tbody>
					</table>
				</div>
			</div>
		</div>

		<!-- 이용안내 -->
		<div class="guide-box">

			<h3>이용안내</h3>

			<div class="guide-steps">
				<!-- 배송 시작 -->
				<div class="guide-step-item">
					<div class="step-circle">
						<img
							src="${pageContext.request.contextPath}/images/delivery_start.png"
							alt="배송시작">
					</div>

					<div class="step-content">
						<div class="step-title">1. 배송시작</div>

						<div class="step-desc">배송 예정 목록에서 '상세보기'를 클릭하여 배송상세 화면으로 이동
							후 '배송 중' 버튼을 눌러주세요.</div>
					</div>
				</div>
				<!-- 배송중 -->
				<div class="guide-step-item">
					<div class="step-circle">
						<img
							src="${pageContext.request.contextPath}/images/delivery_ing.png"
							alt="배송중">
					</div>
					<div class="step-content">
						<div class="step-title">2. 배송중</div>

						<div class="step-desc">고객에게 상품을 안전하게 전달하는 단계입니다.</div>
					</div>
				</div>
				<!-- 배송 완료 -->
				<div class="guide-step-item">
					<div class="step-circle">
						<img
							src="${pageContext.request.contextPath}/images/delivery_done.png"
							alt="배송완료">
					</div>

					<div class="step-content">
						<div class="step-title">3. 배송완료</div>

						<div class="step-desc">'배송 중' 상태에서 고객에게 전달 완료 후 '배송완료' 버튼을
							눌러 완료처리해주세요.</div>
					</div>
				</div>
			</div>
		</div>
	</div>
	<%@ include file="/common/footer.jsp"%>

</body>
</html>