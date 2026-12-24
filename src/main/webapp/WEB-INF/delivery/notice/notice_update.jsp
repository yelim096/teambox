<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>공지사항 수정</title>
<%@ include file="/../common/header.jsp"%>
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
				<h1>공지사항 수정</h1>
				<p>등록된 공지사항 내용을 수정합니다.</p>
			</div>
		</div>

		<section class="card">
			<form
				action="${pageContext.request.contextPath}/notice/notice_update"
				method="post" class="form">

				<input type="hidden" name="nid" value="${notice.nid}">

				<div class="form-row">
					<label for="title"> 제목 <span class="required">*</span>
					</label>
					<div class="field">
						<input type="text" id="title" name="title" value="${notice.title}"
							placeholder="공지사항 제목을 입력해주세요." required>
					</div>
				</div>

				<div class="form-row content-row">
					<label for="content"> 내용 <span class="required">*</span>
					</label>
					<div class="field">
						<textarea id="content" name="content"
							placeholder="공지사항 내용을 입력해주세요." required>${notice.content}</textarea>
					</div>
				</div>

				<div class="form-row">
					<label for="admin">작성자</label>
					<div class="field">
						<input type="text" id="admin" name="admin" value="${notice.admin}"
							readonly>
					</div>
				</div>

				<div class="form-row">
					<label>작성일</label>
					<div class="field">
						<input type="text" value="${notice.createday}" readonly>
					</div>
				</div>

				<div class="form-row">
					<label>중요공지</label>
					<div class="field">
						<label class="check"> <input type="checkbox"
							id="important" name="important" value="Y"
							<c:if test="${notice.important == 'Y'}">checked</c:if>> <span>중요공지로
								등록</span>
						</label>
					</div>
				</div>

				<div class="btn-area form-btn">
					<button type="button" class="btn btn-basic"
						onclick="history.back()">취소</button>
					<button type="submit" class="btn btn-primary">수정 완료</button>
				</div>
			</form>
		</section>
	</main>
	<%@ include file="/../common/footer.jsp"%>
</body>
</html>