<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>지점 상세</title>
<%@ include file="/../common/header.jsp" %>
<style>
html, body {
	width: 100%;
	min-height: 100%;
	margin: 0;
	padding: 0;
}
</style>
<link rel="stylesheet"
	href="https://fonts.googleapis.com/css2?family=Material+Symbols+Rounded:opsz,wght,FILL,GRAD@20..48,400,0,0">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/spot.css">
</head>

<body>

	<main class="wrap">
		<div class="page-head">
			<div class="page-title">
				<h1>지점 상세</h1>
				<p>등록된 지점의 상세 정보를 확인합니다.</p>
			</div>
		</div>

		<section class="card detail">

			<div class="detail-row">
				<div class="detail-label">지점 코드</div>
				<div class="detail-value detail-title">${spot.spotCode}</div>
			</div>

			<div class="detail-row">
				<div class="detail-label">지점명</div>
				<div class="detail-value">${spot.spotName}</div>
			</div>

			<div class="detail-row">
				<div class="detail-label">지점장</div>
				<div class="detail-value">${spot.manager}</div>
			</div>

			<div class="detail-row">
				<div class="detail-label">연락처</div>
				<div class="detail-value">${spot.phone}</div>
			</div>

			<div class="detail-row">
				<div class="detail-label">주소</div>
				<div class="detail-value">${spot.address}</div>
			</div>

			<div class="detail-row">
				<div class="detail-label">메모</div>
				<div class="detail-value">${spot.memo}</div>
			</div>

			<div class="detail-row">
				<div class="detail-label">등록일</div>
				<div class="detail-value">${spot.regDate}</div>
			</div>

			<div class="detail-row">
				<div class="detail-label">상태</div>
				<div class="detail-value">
					<c:choose>
						<c:when test="${spot.status == 'Y'}">
							<span class="badge badge-use">사용</span>
						</c:when>
						<c:otherwise>
							<span class="badge badge-stop">사용중지</span>
						</c:otherwise>
					</c:choose>
				</div>
			</div>

		</section>

		<div class="detail-btn">
			<button type="button" class="btn btn-basic"
				onclick="location.href='${pageContext.request.contextPath}/spot/spot_list'">
				목록</button>

			<button type="button" class="btn btn-primary"
				onclick="updateSpot(${spot.sid})">수정</button>

			<button type="button" class="btn btn-delete"
				onclick="deleteSpot(${spot.sid})">삭제</button>
		</div>
	</main>

	<script>
function updateSpot(sid) {
	location.href = "${pageContext.request.contextPath}/spot/spot_update?sid=" + sid;
}

function deleteSpot(sid) {
	if (confirm("지점을 삭제하시겠습니까?")) {
		location.href = "${pageContext.request.contextPath}/spot/spot_delete?sid=" + sid;
	}
}
</script>
<%@ include file="/../common/footer.jsp"%>
</body>
</html>