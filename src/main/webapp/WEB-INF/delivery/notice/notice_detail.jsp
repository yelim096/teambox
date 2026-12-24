<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>공지사항 상세</title>
<%@ include file="/../common/header.jsp" %>
<style>
@import
	url("https://cdn.jsdelivr.net/gh/sunn-us/SUIT/fonts/static/woff2/SUIT.css")
	;
html, body {
	width: 100%;
	min-height: 100%;
	margin: 0;
	padding: 0;
}
</style>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/notice.css">
</head>

<body>

	<main class="wrap">
		<div class="page-head">
			<div class="page-title">
				<h1>공지사항 상세</h1>
				<p>등록된 공지사항의 상세 내용을 확인합니다.</p>
			</div>
		</div>

		<section class="card detail">
			<div class="detail-row">
				<div class="detail-label">구분</div>
				<div class="detail-value">
					<c:choose>
						<c:when test="${notice.important == 'Y'}">
							<span class="badge badge-important">중요공지</span>
						</c:when>
						<c:otherwise>
							<span class="badge badge-normal">일반공지</span>
						</c:otherwise>
					</c:choose>
				</div>
			</div>

			<div class="detail-row">
				<div class="detail-label">공지번호</div>
				<div class="detail-value">${notice.nid}</div>
			</div>

			<div class="detail-row">
				<div class="detail-label">제목</div>
				<div class="detail-value detail-title">${notice.title}</div>
			</div>

			<div class="detail-row">
				<div class="detail-label">작성자</div>
				<div class="detail-value">${notice.admin}</div>
			</div>

			<div class="detail-row">
				<div class="detail-label">작성일</div>
				<div class="detail-value">${notice.createday}</div>
			</div>

			<div class="detail-row content-detail">
				<div class="detail-label">내용</div>
				<div class="detail-value detail-content">${notice.content}</div>
			</div>
		</section>

		<div class="btn-area">
			<button type="button" class="btn btn-basic"
				onclick="location.href='${pageContext.request.contextPath}/notice/notice_list'">
				목록</button>

			<button type="button" class="btn btn-primary"
				onclick="updateNotice(${notice.nid})">수정</button>

			<button type="button" class="btn btn-delete"
				onclick="deleteNotice(${notice.nid})">삭제</button>
		</div>
	</main>

	<script>
function updateNotice(nid) {
	location.href = "${pageContext.request.contextPath}/notice/notice_update?nid=" + nid;
}

function deleteNotice(nid) {
	if (confirm("공지사항을 삭제하시겠습니까?")) {
		location.href = "${pageContext.request.contextPath}/notice/notice_delete?nid=" + nid;
	}
}
</script>
<%@ include file="/../common/footer.jsp" %>
</body>
</html>