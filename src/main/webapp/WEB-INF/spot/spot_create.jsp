<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>지점 등록</title>
<%@ include file="/../common/header.jsp"%>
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
<script>
	function formatPhone(input) {
		let value = input.value.replace(/[^0-9]/g, "");
		if (value.startsWith("02")) {
			if (value.length <= 2) {
				input.value = value;
			} else if (value.length <= 5) {
				input.value = value.replace(/(\d{2})(\d+)/, "$1-$2");
			} else if (value.length <= 9) {
				input.value = value.replace(/(\d{2})(\d{3})(\d+)/, "$1-$2-$3");
			} else {
				value = value.substring(0, 10);
				input.value = value
						.replace(/(\d{2})(\d{4})(\d{4})/, "$1-$2-$3");
			}
		} else {
			value = value.substring(0, 11);
			if (value.length <= 3) {
				input.value = value;
			} else if (value.length <= 7) {
				input.value = value.replace(/(\d{3})(\d+)/, "$1-$2");
			} else if (value.length <= 10) {
				input.value = value.replace(/(\d{3})(\d{3})(\d+)/, "$1-$2-$3");
			} else {
				input.value = value
						.replace(/(\d{3})(\d{4})(\d{4})/, "$1-$2-$3");
			}
		}
	}
</script>

<body>

	<main class="wrap">

		<div class="page-head">
			<div class="page-title">
				<h1>지점 등록</h1>
				<p>회사의 새로운 지점을 등록합니다.</p>
			</div>

			<button type="button" class="btn btn-basic"
				onclick="location.href='${pageContext.request.contextPath}/spot/spot_list'">
				<span class="material-symbols-rounded">list</span> 목록
			</button>
		</div>

		<section class="card">

			<form action="${pageContext.request.contextPath}/spot/spot_create"
				method="post" class="form">

				<div class="form-row">
					<label for="spotCode"> 지점 코드 <span class="required">*</span>
					</label>

					<div class="field">
						<input type="text" id="spotCode" name="spotCode"
							placeholder="지점 코드를 입력해주세요. 예: B010" required>
					</div>
				</div>

				<div class="form-row">
					<label for="spotName"> 지점명 <span class="required">*</span>
					</label>

					<div class="field">
						<input type="text" id="spotName" name="spotName"
							placeholder="지점명을 입력해주세요." required>
					</div>
				</div>

				<div class="form-row">
					<label for="manager"> 지점장 <span class="required">*</span>
					</label>

					<div class="field">
						<input type="text" id="manager" name="manager"
							placeholder="지점장 이름을 입력해주세요." required>
					</div>
				</div>

				<div class="form-row">
					<label for="phone">연락처 <span class="required">*</span></label>
					<div class="field">
						<input type="text" id="phone" name="phone"
							placeholder="연락처를 입력해주세요. 예: 010-1234-5678" maxlength="13"
							oninput="formatPhone(this)" required>
					</div>
				</div>

				<div class="form-row">
					<label for="address"> 주소 <span class="required">*</span>
					</label>

					<div class="field">
						<input type="text" id="address" name="address"
							placeholder="주소를 입력해주세요." required>
					</div>
				</div>

				<div class="form-row memo-row">
					<label for="memo">메모</label>

					<div class="field">
						<textarea id="memo" name="memo" placeholder="지점 관련 메모를 입력해주세요."></textarea>
					</div>
				</div>

				<div class="form-row">
					<label for="regDate"> 등록일 <span class="required">*</span>
					</label>

					<div class="field">
						<input type="date" id="regDate" name="regDate"
							value="<%=java.time.LocalDate.now()%>" required>
					</div>
				</div>

				<div class="form-row">
					<label> 상태 <span class="required">*</span>
					</label>

					<div class="field">
						<div class="radio">
							<label> <input type="radio" name="status" value="Y"
								checked> <span>사용</span>
							</label> <label> <input type="radio" name="status" value="N">
								<span>사용중지</span>
							</label>
						</div>
					</div>
				</div>

				<div class="btn-area">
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