<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="com.driver.DriverDTO"%>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>내 정보 | teamBox</title>
<link rel="stylesheet"
	href="https://fonts.googleapis.com/css2?family=Material+Symbols+Rounded:opsz,wght,FILL,GRAD@20..48,400,0,0">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/driver/drivermyinfo.css">
</head>
<body>
	<%@ include file="/common/driver_header.jsp"%>
	<%
	DriverDTO driver = (DriverDTO) request.getAttribute("driver");
	String msg = (String) request.getAttribute("msg");
	if (driver == null) {
		driver = new DriverDTO();
	}
	String savedName = driver.getSaved_name();
	boolean hasImage = savedName != null && !savedName.isEmpty();
	%>

	<main class="myinfo-wrap">
		<div class="page-head">
			<h1>내 정보</h1>
			<p>내 정보를 확인하고 필요한 정보를 수정할 수 있습니다.</p>
		</div>

		<section class="myinfo-card">
			<div class="card-head">
				<div>
					<h2>배송기사 정보</h2>
					<p>변경할 정보를 입력한 후 수정 버튼을 눌러주세요.</p>
				</div>
			</div>

			<%
			if (msg != null) {
			%>
			<div class="message-box"><%=msg%></div>
			<%
			}
			%>

			<form
				action="${pageContext.request.contextPath}/driver/myinfo.driver"
				method="post" enctype="multipart/form-data" class="myinfo-form"
				onsubmit="return checkForm();">

				<div class="form-section">
					<h3 class="section-title">프로필 사진</h3>
					<div class="profile-section">
						<div id="profilePreview"
							class="profile-preview <%=hasImage ? "has-image" : ""%>">
							<%
							if (hasImage) {
							%>
							<img
								src="${pageContext.request.contextPath}/driverImages/<%=savedName%>"
								alt="배송기사 프로필">
							<%
							} else {
							%>
							<span class="material-symbols-rounded">person</span>
							<%
							}
							%>
						</div>
						<div class="profile-info">
							<strong><%=driver.getDriver_nm() == null ? "" : driver.getDriver_nm()%>
								기사님</strong>
							<p>프로필 사진을 변경할 수 있습니다.</p>
							<label for="profile_img" class="profile-btn">사진 변경</label>
							 <input type="file" id="profile_img" name="profile_img" accept="image/*" onchange="previewImage(this)">
						</div>
					</div>
				</div>

				<div class="form-section">
					<h3 class="section-title">기본 정보</h3>

					<div class="form-row">
						<div class="form-group">
							<label class="form-label">기사번호</label> 
							<input type="text"
								class="form-control readonly" value="<%=driver.getDriver_no()%>"
								readonly>
						</div>

						<div class="form-group">
							<label class="form-label">아이디</label> 
							<input type="text"
								class="form-control readonly"
								value="<%=driver.getLogin_id() == null ? "" : driver.getLogin_id()%>"
								readonly>
						</div>
					</div>

					<div class="form-row">
						<div class="form-group">
							<label class="form-label" for="driver_nm"> 이름 <span
								class="required">*</span>
							</label> 
							<input type="text" id="driver_nm" name="driver_nm"
								class="form-control"
								value="<%=driver.getDriver_nm() == null ? "" : driver.getDriver_nm()%>"
								maxlength="5" required>
						</div>

						<div class="form-group">
							<label class="form-label" for="driver_tel"> 연락처 <span
								class="required">*</span>
							</label> 
							<input type="text" id="driver_tel" name="driver_tel"
								class="form-control"
								value="<%=driver.getDriver_tel() == null ? "" : driver.getDriver_tel()%>"
								maxlength="13" placeholder="010-0000-0000"
								oninput="formatPhone(this)" required>
						</div>
					</div>
				</div>

				<div class="form-section">
					<h3 class="section-title">비밀번호 변경</h3>
					<p class="section-desc">비밀번호를 변경하지 않으려면 비워두세요.</p>

					<div class="form-row">
						<div class="form-group">
							<label class="form-label" for="password">새 비밀번호</label>
							<div class="password-wrap">
								<input type="password" id="password" name="password"
									class="form-control" maxlength="30" placeholder="변경할 때만 입력">
								<button type="button" class="password-eye"
									onclick="togglePassword('password')">
									<span class="material-symbols-rounded">visibility</span>
								</button>
							</div>
						</div>

						<div class="form-group">
							<label class="form-label" for="password_confirm">새 비밀번호
								확인</label>
							<div class="password-wrap">
								<input type="password" id="password_confirm"
									class="form-control" maxlength="30" placeholder="비밀번호를 다시 입력">
								<button type="button" class="password-eye"
									onclick="togglePassword('password_confirm')">
									<span class="material-symbols-rounded">visibility</span>
								</button>
							</div>
						</div>
					</div>
				</div>

				<div class="form-buttons">
					<a href="${pageContext.request.contextPath}/driver/index.driver"
						class="btn btn-cancel">취소</a>
					<button type="submit" class="btn btn-primary">수정하기</button>
				</div>
			</form>
		</section>
	</main>

	<script>
		function togglePassword(id) {
			const input = document.getElementById(id);
			input.type = input.type === "password" ? "text" : "password";
		}

		function formatPhone(input) {
			let value = input.value.replace(/[^0-9]/g, "");
			value = value.substring(0, 11);

			if (value.length <= 3) {
				input.value = value;
			} else if (value.length <= 7) {
				input.value = value.substring(0, 3) + "-" + value.substring(3);
			} else {
				input.value = value.substring(0, 3) + "-"
						+ value.substring(3, 7) + "-" + value.substring(7);
			}
		}

		function checkForm() {
			const password = document.getElementById("password").value;
			const confirmPassword = document.getElementById("password_confirm").value;
			const tel = document.getElementById("driver_tel").value.trim();
			const driver_nm = document.getElementById("driver_nm").value.trim();

			if (password !== confirmPassword) {
				alert("비밀번호가 일치하지 않습니다.");
				document.getElementById("password_confirm").focus();
				return false;
			}else{
				if(password != null && password != ''){
					if(!/^(?=.*[A-Za-z])(?=.*\d)(?=.*[!@#$%^&*])[A-Za-z\d!@#$%^&*]{8,20}$/.test(password)){
						 alert('비밀번호는 영문, 숫자, 특수문자를 포함하여 8~20자로 입력해주세요.');
						 return false;
					}
				}
			}

			if (!/^010-\d{4}-\d{4}$/.test(tel)) {
				alert("연락처는 010-0000-0000 형식으로 입력해주세요.");
				document.getElementById("driver_tel").focus();
				return false;
			}
			
			if (!/^[a-zA-Z\s가-힣]+$/.test(driver_nm)) {
				alert("이름은 영어, 한글(자음,모음만 불가), 공백문자만 가능합니다.");
				document.getElementById("driver_tel").focus();
				return false;
			}

			return window.confirm("내 정보를 수정하시겠습니까?");
		}

		function previewImage(input) {
			const preview = document.getElementById("profilePreview");

			if (!input.files || !input.files[0]) {
				return;
			}

			const file = input.files[0];

			if (!file.type.startsWith("image/")) {
				alert("이미지 파일만 등록할 수 있습니다.");
				input.value = "";
				return;
			}

			const reader = new FileReader();

			reader.onload = function(e) {
				preview.classList.add("has-image");
				preview.innerHTML = '<img src="'+e.target.result+'" alt="프로필 미리보기">';
			};

			reader.readAsDataURL(file);
		}

		document.addEventListener("DOMContentLoaded", function() {
			const tel = document.getElementById("driver_tel");
			if (tel) {
				formatPhone(tel);
			}
		});
	</script>

	<%@ include file="/common/footer.jsp"%>
</body>
</html>
