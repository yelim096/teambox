<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>배송 등록</title>
<%@ include file="/../common/header.jsp"%>
<link rel="stylesheet"
	href="https://fonts.googleapis.com/css2?family=Material+Symbols+Rounded:opsz,wght,FILL,GRAD@20..48,400,0,0">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/spot.css">
<style>
/* 송장 번호 버튼 글자 세로 쏠림 방지 스타일 */
.field .btn {
	white-space: nowrap; /* 줄바꿈 방지 */
	min-width: 60px; /* 버튼의 최소 너비 확보 */
}

/* 담당자 ID select 박스 스타일 커스텀 */
.field select {
	width: 100%;
	height: 42px; /* input 높이와 동일하게 조절 */
	padding: 0 35px 0 12px;
	font-size: 14px;
	color: #333;
	background-color: #fff;
	border: 1px solid #e2e8f0; /* input border 색상 기준 */
	border-radius: 6px;
	outline: none;
	box-sizing: border-box;
	transition: border-color 0.2s ease, box-shadow 0.2s ease;
	/* 브라우저 기본 화살표 제거 */
	-webkit-appearance: none;
	-moz-appearance: none;
	appearance: none;
	/* 커스텀 화살표 아이콘 적용 */
	background-image: url("data:image/svg+xml;charset=UTF-8,%3csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%20a0aec0' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3e%3cpolyline points='6 9 12 15 18 9'%3e%3c/polyline%3e%3c/svg%3e");
	background-repeat: no-repeat;
	background-position: right 12px center;
	background-size: 16px;
}

/* 포커스 상태 스타일 */
.field select:focus {
	border-color: #2563eb;
	box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

/* 선택 안된 기본 옵션(안내 문구) 색상 지정 */
.field select:invalid {
	color: #a0aec0;
}
</style>
</head>
<body>
	<main class="wrap">

	<div class="page-head">
		<div class="page-title">
			<h1>배송 등록</h1>
			<p>배송 정보를 등록 합니다.</p>
		</div>
	</div>

	<section class="card">
	<form action="/DeliveryCreate.delivery" method="POST">
		<div class="form-row">
			<label for="spotName"> 배송상태 <span class="required">*</span></label>
			<div class="field">
				<input type="text" name="statuses" placeholder="배송 상태를 입력해주세요. 예: 배송준비중" required>
			</div>
		</div>
	
		<div class="form-row">
			<label for="spotName"> 송장 번호 <span class="required">*</span></label>
			<div class="field">
				<input type="text" name="tr_num" id="tr_num" placeholder="버튼을 클릭 해주세요." required readOnly>
				<button type="button" class="btn btn-primary" onclick="setTimestamp()">입력</button>
			</div>
		</div>	
	
		<div class="form-row">
			<label for="manager"> 보내는 사람 <span class="required">*</span></label>
			<div class="field">
				<input type="text" name="snd_nm" placeholder="보내는 사람을 입력해주세요." required>
			</div>
		</div>
	
		<div class="form-row">
			<label for="manager"> 주문자 연락처 <span class="required">*</span></label>
			<div class="field">
				<input type="text" name="snd_tel" placeholder="주문자 연락처를 입력해주세요." required>
			</div>
		</div>
	
		<div class="form-row">
			<label for="manager"> 수취인명 <span class="required">*</span></label>
			<div class="field">
				<input type="text" name="rcv_nm" placeholder="수취인명을 입력해주세요." required>
			</div>
		</div>
	
		<div class="form-row">
			<label for="manager"> 수취인 연락처 <span class="required">*</span></label>
			<div class="field">
				<input type="text" name="rcv_tel" placeholder="수취인 연락처를 입력해주세요." required>
			</div>
		</div>
	
		<div class="form-row">
			<label for="manager"> 수취인주소 <span class="required">*</span></label>
			<div class="field">
				<input type="text" name="address" placeholder="수취인주소를 입력해주세요." required>
			</div>
		</div>
	
		<div class="form-row">
			<label for="manager"> 담당자ID <span class="required">*</span></label>
			<div class="field">
				<select name="mgr" id="mgr" required>
					<option value="" disabled selected hidden>담당자를 선택해주세요.</option>
				</select>	
				<script>
				window.onload=function(){
					var xhttp = new XMLHttpRequest();
				
					xhttp.onreadystatechange = function(){
						console.log("xhttp.readyState: ", xhttp.readyState);
						if( xhttp.readyState == 4 && (xhttp.status >= 200 && xhttp.status < 300)){
							let list = JSON.parse( xhttp.response );
							list.forEach(function(obj, idx){
								let optTag = document.createElement("option");
								optTag.value = obj;
								optTag.innerText = obj;
								document.getElementById("mgr").append(optTag);
							});
						}
					};
				
					xhttp.open("GET", "/DeliveryMGRList.delivery", true);
					xhttp.send();
				}
				</script>
			</div>
		</div>
	
		<div class="btn-area">
			<button type="button" class="btn btn-basic" onclick="history.back()">취소</button>
			<button type="submit" class="btn btn-primary">등록</button>
		</div>
	</form>

	<script>
		function setTimestamp() {
			const timestamp = new Date().getTime();
			document.getElementById('tr_num').value = timestamp;
		}
	</script>
	<%@ include file="/../common/footer.jsp"%>
</body>
</html>