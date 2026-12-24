<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>공지사항 등록</title>
<%@ include file="/../common/header.jsp"%>
<style>
@import url("https://cdn.jsdelivr.net/gh/sunn-us/SUIT/fonts/static/woff2/SUIT.css");
html, body {
	width: 100%;
	min-height: 100%;
	margin: 0;
	padding: 0;
}
@media (max-width: 1024px) {

    .wrap {
        width: calc(100% - 48px);
        max-width: 1200px;
        margin: 0 auto;
        padding: 36px 0 60px;
    }

    .page-head {
        margin-bottom: 22px;
    }

    .page-title h1 {
        font-size: 26px;
        margin-bottom: 6px;
    }

    .page-title p {
        font-size: 13px;
    }

    .card {
        width: 100%;
        border-radius: 8px;
    }

    .form-row > label {
        width: 145px;
        min-width: 145px;
        padding: 0 18px;
    }

    .field {
        padding: 14px 18px;
    }

    .content-row {
        min-height: 250px;
    }

    .content-row .field {
        padding-top: 18px;
        padding-bottom: 18px;
    }

    .content-row textarea {
        min-height: 210px;
    }

    .form-btn {
        padding: 20px;
    }
}

@media (max-width: 768px) {

    body {
        background: #F8FAFC;
    }

    .wrap {
        width: calc(100% - 32px);
        margin: 0 auto;
        padding: 28px 0 44px;
    }

    /* 페이지 제목 */
    .page-head {
        min-height: auto;
        margin-bottom: 18px;
    }

    .page-title h1 {
        font-size: 24px;
        line-height: 1.35;
        margin-bottom: 5px;
        letter-spacing: -0.4px;
    }

    .page-title p {
        font-size: 13px;
        line-height: 1.5;
        color: #64748B;
    }

    /* 카드 */
    .card {
        width: 100%;
        border-radius: 10px;
        background: #FFFFFF;
        box-shadow: 0 2px 8px rgba(15, 23, 42, 0.04);
    }

    /* 폼 */
    .form-row {
        display: block;
        min-height: auto;
    }

    .form-row > label {
        display: flex;
        align-items: center;

        width: 100%;
        min-width: 0;
        min-height: 44px;

        padding: 12px 16px;

        background: #F8F9FD;
        border-right: 0;
        border-bottom: 1px solid #E5EAF0;

        font-size: 13px;
        font-weight: 700;
        color: #334155;
    }

    .field {
        width: 100%;
        padding: 14px 16px 16px;
        background: #FFFFFF;
    }

    /* 입력창 */
    .field input[type="text"] {
        width: 100%;
        height: 44px;

        padding: 0 13px;

        border: 1px solid #D7DEE8;
        border-radius: 6px;

        font-size: 14px;
        color: #0F172A;
        background: #FFFFFF;

        transition: border-color 0.15s,
                    box-shadow 0.15s;
    }

    .field input[type="text"]:focus {
        border-color: #2471E6;
        box-shadow: 0 0 0 3px rgba(36, 113, 230, 0.08);
        outline: none;
    }

    .field input::placeholder {
        color: #A5AFBD;
        font-size: 13px;
    }

    /* 내용 */
    .content-row {
        min-height: auto;
    }

    .content-row .field {
        padding: 14px 16px 16px;
    }

    .content-row textarea {
        display: block;

        width: 100%;
        height: 240px;
        min-height: 240px;

        padding: 13px 14px;

        border: 1px solid #D7DEE8;
        border-radius: 6px;

        outline: none;
        resize: vertical;

        font-family: inherit;
        font-size: 14px;
        line-height: 1.65;

        color: #0F172A;
        background: #FFFFFF;

        transition: border-color 0.15s,
                    box-shadow 0.15s;
    }

    .content-row textarea:focus {
        border-color: #2471E6;
        box-shadow: 0 0 0 3px rgba(36, 113, 230, 0.08);
    }

    .content-row textarea::placeholder {
        color: #A5AFBD;
        font-size: 13px;
    }

    /* 작성자 / 작성일 */
    .form-row:nth-of-type(3) .field,
    .form-row:nth-of-type(4) .field {
        padding-top: 14px;
        padding-bottom: 16px;
    }

    .form-row:nth-of-type(3) input,
    .form-row:nth-of-type(4) input {
        background: #F8FAFC;
        color: #64748B;
    }

    /* 중요공지 */
    .form-row:nth-of-type(5) .field {
        padding-top: 15px;
        padding-bottom: 17px;
    }

    .check {
        display: inline-flex;
        align-items: center;
        gap: 9px;

        font-size: 14px;
        color: #475569;

        cursor: pointer;
    }

    .check input[type="checkbox"] {
        width: 18px;
        height: 18px;
        margin: 0;

        accent-color: #2471E6;
        cursor: pointer;
    }

    /* 버튼 */
    .form-btn {
        display: flex;
        align-items: center;

        gap: 8px;
        padding: 18px 16px;

        background: #FFFFFF;
    }

    .form-btn .btn {
        flex: 1;
        height: 44px;

        border-radius: 6px;

        font-size: 14px;
        font-weight: 600;
    }
}

@media (max-width: 480px) {

    .wrap {
        width: calc(100% - 24px);
        padding: 22px 0 36px;
    }

    .page-head {
        margin-bottom: 15px;
    }

    .page-title h1 {
        font-size: 21px;
        letter-spacing: -0.5px;
    }

    .page-title p {
        font-size: 12px;
    }
    .card {
        border-radius: 9px;
    }
    .form-row > label {
        min-height: 42px;
        padding: 11px 14px;
        font-size: 13px;
    }
    .field {
        padding: 12px 14px 14px;
    }

    .field input[type="text"] {
        height: 44px;
        padding: 0 12px;

        border-radius: 6px;
        font-size: 14px;
    }

    .field input::placeholder {
        font-size: 12px;
    }

    /* 내용 */
    .content-row .field {
        padding: 12px 14px 14px;
    }

    .content-row textarea {
        height: 210px;
        min-height: 210px;

        padding: 12px;

        border-radius: 6px;

        font-size: 13px;
        line-height: 1.65;
    }

    .content-row textarea::placeholder {
        font-size: 12px;
    }

    /* 중요공지 */
    .form-row:nth-of-type(5) .field {
        padding: 13px 14px 15px;
    }

    .check {
        font-size: 13px;
    }

    /* 버튼 */
    .form-btn {
        padding: 15px 14px;
        gap: 7px;
    }

    .form-btn .btn {
        height: 43px;
        font-size: 13px;
    }
}
@media (max-width: 360px) {

    .wrap {
        width: calc(100% - 20px);
        padding-top: 20px;
    }

    .page-title h1 {
        font-size: 20px;
    }

    .page-title p {
        font-size: 11px;
    }

    .form-row > label {
        padding-left: 12px;
        padding-right: 12px;
    }

    .field {
        padding-left: 12px;
        padding-right: 12px;
    }

    .content-row textarea {
        height: 190px;
        min-height: 190px;
    }

    .form-btn {
        padding-left: 12px;
        padding-right: 12px;
    }
}

</style>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/notice.css">
</head>

<body>
	<main class="wrap">
		<div class="page-head">
			<div class="page-title">
				<h1>공지사항 등록</h1>
				<p>새로운 회사 공지사항을 등록합니다.</p>
			</div>
		</div>

		<section class="card">
			<form
				action="${pageContext.request.contextPath}/notice/notice_create"
				method="post" class="form">

				<div class="form-row">
					<label for="title"> 제목 <span class="required">*</span>
					</label>
					<div class="field">
						<input type="text" id="title" name="title"
							placeholder="공지사항 제목을 입력해주세요." required>
					</div>
				</div>

				<div class="form-row content-row">
					<label for="content"> 내용 <span class="required">*</span>
					</label>
					<div class="field">
						<textarea id="content" name="content"
							placeholder="공지사항 내용을 입력해주세요." required></textarea>
					</div>
				</div>

				<div class="form-row">
					<label for="admin">작성자</label>
					<div class="field">
						<input type="text" id="admin" name="admin" value="관리자" readonly>
					</div>
				</div>

				<div class="form-row">
					<label>작성일</label>
					<div class="field">
						<input type="text" value="<%=java.time.LocalDate.now()%>" readonly>
					</div>
				</div>

				<div class="form-row">
					<label>중요공지</label>
					<div class="field">
						<label class="check"> <input type="checkbox"
							id="important" name="important" value="Y"> <span>중요공지로
								등록</span>
						</label>
					</div>
				</div>

				<div class="btn-area form-btn">
					<button type="button" class="btn btn-basic"
						onclick="history.back()">취소</button>
					<button type="submit" class="btn btn-primary">등록</button>
				</div>
			</form>
		</section>
	</main>
	<%@ include file="/../common/footer.jsp"%>
</body>
</html>