<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<%@ page import="java.time.LocalDate"%>
<%@ page import="java.util.List"%>
<%@ page import="com.spot.SpotDTO"%>
<%@ page import="com.driver.DriverDTO"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<meta charset="UTF-8">

<title>배송기사 등록 | teamBox</title>

<script src="${pageContext.request.contextPath}/js/driverValidation.js"></script>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/delivery/dr_Create.css">
</head>
<body>
	<%@ include file="/../common/header.jsp"%>
	<main class="driver-container">
		<div class="page-header">
			<h1>배송기사 등록</h1>
			<p>배송기사 정보를 입력하여 새로운 배송기사를 등록할 수 있습니다.</p>
		</div>
		<section class="driver-card">
			<div class="card-header">
				<h2>배송기사 정보</h2>
				<p>필수 정보를 입력한 후 등록 버튼을 눌러주세요.</p>
			</div>
			<%
			String msg = (String) request.getAttribute("msg");

			if (msg != null) {
			%>
			<div class="message-box">
				<%=msg%>
			</div>
			<%
			}
			%>
			<form class="driver-form"
				action="${pageContext.request.contextPath}/driver/create.driver"
				method="post" enctype="multipart/form-data"
				onsubmit="return checkDriverForm(false);">
				<div class="form-section">
					<h3 class="section-title">프로필 사진</h3>
					<div class="profile-section">
						<div class="profile-preview" id="profilePreview">사진 없음</div>
						<div class="profile-upload">
							<label for="profile_img"> 사진 등록 </label> <input id="profile_img"
								type="file" name="profile_img" accept="image/*"
								onchange="previewImage(this)">
							<p class="profile-help">JPG, PNG 등의 이미지 파일을 등록할 수 있습니다.</p>

						</div>
					</div>

				</div>

				<div class="form-section">
					<h3 class="section-title">기본 정보</h3>
					<div class="form-row">
						<div class="form-group">
							<label class="form-label"> NO. </label> 
							<input class="form-control" type="text"
								value="${empty nextDriverNo ? 1 : nextDriverNo}" readonly>
						</div>

						<div class="form-group">
							<label class="form-label" for="login_id"> 아이디 <span
								class="required">*</span>
							</label>
							<div class="login-id-wrap">
								<input class="form-control" type="text" name="login_id"
									id="login_id" maxlength="20" value="${driver.login_id}" required>
							</div>
							<span class="login-id-message" id="loginIdMessage"> </span>
						</div>
					</div>


					<div class="form-row">
						<div class="form-group">
							<label class="form-label" for="password"> 비밀번호 <span
								class="required">*</span>
							</label>
							<div class="password-wrap">
								<input class="form-control" id="password" type="password"
									name="password" maxlength="30" placeholder="비밀번호 입력" required>
								<button class="password-button" type="button"
									onclick="togglePassword('password')">보기</button>
							</div>
						</div>

						<div class="form-group">
							<label class="form-label" for="password_confirm"> 비밀번호 확인
								<span class="required">*</span>
							</label>
							<div class="password-wrap">
								<input class="form-control" id="password_confirm"
									type="password" name="password_confirm" maxlength="30"
									placeholder="비밀번호 확인" required>
								<button class="password-button" type="button"
									onclick="togglePassword('password_confirm')">보기</button>
							</div>
						</div>
					</div>

					<div class="form-row">
						<div class="form-group">
							<label class="form-label" for="driver_nm"> 기사명 <span
								class="required">*</span>
							</label> <input class="form-control" type="text" name="driver_nm"
								id="driver_nm" maxlength="5" value="${driver.driver_nm}" required>
						</div>
						<div class="form-group">
							<label class="form-label" for="driver_tel"> 연락처 <span
								class="required">*</span>
							</label> <input class="form-control" type="text" name="driver_tel"
								id="driver_tel" maxlength="13" placeholder="010-0000-0000"
								autocomplete="off" value="${driver.driver_tel}" oninput="formatPhone(this)" required>
						</div>
					</div>
				</div>

				<div class="form-section">
					<h3 class="section-title">소속 및 상태</h3>
					<div class="form-row">
						<div class="form-group">
							<label class="form-label" for="spot_code"> 소속 지점 <span
								class="required">*</span>
							</label>
							<%
							List<SpotDTO> spotList = (List<SpotDTO>) request.getAttribute("spotList");

							if (spotList == null) {
								spotList = java.util.Collections.emptyList();
							}

							DriverDTO formDriver = (DriverDTO) request.getAttribute("driver");
							String selectedSpotCode = "";
							if (formDriver != null && formDriver.getSpot_code() != null) {
								selectedSpotCode = formDriver.getSpot_code();
							}
							%>


							<select class="form-control" id="spot_code" name="spot_code" required>
								<option value="">지점을 선택하세요</option>
								<%
								if (!spotList.isEmpty()) {

									for (SpotDTO spot : spotList) {

										String spotCode = spot.getSpotCode();

										String spotName = spot.getSpotName();

										boolean selected = spotCode != null && spotCode.equals(selectedSpotCode);
								%>
								<option value="<%=spotCode%>" <%=selected ? "selected" : ""%>>

									<%=spotName%>
								</option>
								<%
								}
								} else {
								%>
								<option value="">등록된 지점이 없습니다.</option>
								<%
								}
								%>
							</select>
						</div>

						<div class="form-group">
							<label class="form-label"> 기사 상태 </label>
							<div class="status-wrap">
								<div class="status-option active">
									<input type="radio" id="status_active" name="driver_status"
										value="재직" ${driver.driver_status}checked> <label for="status_active">
										재직 </label>
								</div>

								<div class="status-option leave">
									<input type="radio" id="status_leave" name="driver_status"
										value="휴직"> <label for="status_leave"> 휴직 </label>
								</div>

								<div class="status-option retired">
									<input type="radio" id="status_retired" name="driver_status"
										value="퇴사"> <label for="status_retired"> 퇴사 </label>
								</div>
							</div>
						</div>
					</div>
				</div>
				<div class="form-section">
					<h3 class="section-title">등록 정보</h3>
					<div class="form-row">
						<div class="form-group">

							<label class="form-label"> 등록일 </label>


							<div class="date-display">

								<%=LocalDate.now()%>

							</div>

						</div>



						<div class="form-group">

							<label class="form-label"> 퇴사일 </label>


							<div class="date-display">-</div>

						</div>


					</div>


				</div>



				<!-- 버튼 -->

				<div class="form-buttons">


					<button type="button" class="btn btn-cancel"
						onclick="history.back();">취소</button>



					<button type="submit" class="btn btn-primary">등록</button>


				</div>


			</form>


		</section>


	</main>



	<script>
	function formatPhone(input) {

		let value =
			input.value.replace(/[^0-9]/g, "");


		if (value.length > 11) {

			value =
				value.substring(0, 11);

		}


		if (value.length >= 1) {

			if (value.charAt(0) !== "0") {

				value = "";

			}

		}


		if (value.length >= 2) {

			if (value.substring(0, 2) !== "01") {

				value =
					value.substring(0, 1);

			}

		}


		if (value.length >= 3) {

			if (value.substring(0, 3) !== "010") {

				value =
					value.substring(0, 2);

			}

		}


		if (value.length <= 3) {

			input.value =
				value;

		} else if (value.length <= 7) {

			input.value =
				value.substring(0, 3)
				+ "-"
				+ value.substring(3);

		} else {

			input.value =
				value.substring(0, 3)
				+ "-"
				+ value.substring(3, 7)
				+ "-"
				+ value.substring(7);

		}

	}
		/* 비밀번호 보기 / 숨기기 */

		function togglePassword(inputId) {

			const input = document.getElementById(inputId);

			if (input.type === "password") {

				input.type = "text";

			} else {

				input.type = "password";

			}

		}

		/* 이미지 미리보기 */

		function previewImage(input) {

			const preview = document.getElementById("profilePreview");

			if (!input.files || !input.files[0]) {
				preview.innerHTML = "사진 없음";

				return;
			}

			const reader = new FileReader();
			reader.onload = function(e) {

				preview.innerHTML = '<img src="' + e.target.result + '" alt="프로필 미리보기">';
			};

			reader.readAsDataURL(input.files[0]);

		}

		/* 미리보기 초기화 */

		function resetPreview() {

			const preview = document.getElementById("profilePreview");

			preview.innerHTML = "사진 없음";

		}

		/* 아이디 중복검사 */

		document
				.getElementById("login_id")
				.addEventListener("blur", function() {
							const loginId = this.value.trim();
							if (loginId === "") {
								document.getElementById("loginIdMessage").innerText = "";
								return;
							}

							const xhttp = new XMLHttpRequest();
							xhttp.onreadystatechange = function() {
								if (xhttp.readyState === 4 && xhttp.status >= 200 && xhttp.status < 300) {

									try {
										const resData = JSON.parse(xhttp.responseText);
										document.getElementById("loginIdMessage").innerText = resData.msg;
										
									} catch (e) {
										console.error("아이디 중복검사 응답 오류", e);
									}

								}

							};

							xhttp.open("GET", "${pageContext.request.contextPath}" + "/driver/idDoubldChk.driver?login_id="
													+ encodeURIComponent(loginId), true);
							xhttp.send();

						});
	</script>

	<!-- 	footer include 지시태그로 복사 -->
	<%@ include file="/../common/footer.jsp"%>

</body>

</html>
