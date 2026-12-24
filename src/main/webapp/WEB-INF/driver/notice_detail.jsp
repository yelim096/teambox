<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8" isELIgnored="false"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1.0">
<title>공지사항 상세</title>
<%@ include file="/common/driver_header.jsp"%>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/driver/driver_notice.css">
<style>
html, body {
	width: 100%;
	min-height: 100%;
	margin: 0;
	padding: 0;
}
</style>

</head>
<body>

	<main class="wrap">
		<div class="page-head">
			<h1>공지사항</h1>
			<p>teamBox의 새로운 소식과 안내사항을 확인하세요.</p>
		</div>

		<section class="card">
			<div class="notice-head">
				<div class="notice-type">
					<c:choose>
						<c:when test="${notice.important == 'Y'}">
							<span class="badge-important">중요 공지</span>
						</c:when>
						<c:otherwise>
							<span class="badge-normal">공지</span>
						</c:otherwise>
					</c:choose>
				</div>

				<h2 class="notice-title">
					<c:out value="${notice.title}" />
				</h2>

				<div class="notice-info">
					<div class="info-item">
						<span class="material-symbols-rounded"></span> <span><c:out
								value="${notice.admin}" /></span>
					</div>

					<div class="info-item">
						<span class="material-symbols-rounded"></span> <span><c:out
								value="${notice.createday}" /></span>
					</div>
				</div>
			</div>

			<div class="notice-body">
				<c:out value="${notice.content}" />
			</div>

			<div class="button-area">
				<button type="button" class="list-btn" onclick="goList()">
					<span class="material-symbols-rounded"></span> 목록으로
				</button>
			</div>
		</section>
	</main>

	<script>
		const contextPath = "${pageContext.request.contextPath}";

		function goList() {
			location.href = contextPath + "/driver/notice_list";
		}
	</script>
	<%@ include file="/common/footer.jsp"%>
</body>
</html>