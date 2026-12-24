<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<%@ page import="com.driver.DriverDTO"%>
<%@ page import="java.util.List"%>
<%@ page import="com.spot.SpotDTO"%>

<!DOCTYPE html>
<html>

<head>
<meta charset="UTF-8">
<title>배송기사 수정 | teamBox</title>
<%@ include file="/../common/header.jsp" %>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/delivery/dr_Update.css">
</head>


<body>
<%

DriverDTO driver = (DriverDTO) request.getAttribute("driver");
String msg = (String) request.getAttribute("msg");
if (driver == null) {
	driver = new DriverDTO();
}

String savedName = driver.getSaved_name();

boolean hasImage = savedName != null && !savedName.isEmpty();

%>
<main class="driver-container">
	<div class="page-header">
		<h1>배송기사 수정</h1>
		<p>
			배송기사 정보를 확인하고 수정할 수 있습니다.
		</p>

	</div>
	<section class="driver-card">
		<div class="card-header">
			<h2>배송기사 정보</h2>
			<p>
				수정할 정보를 입력한 후 수정 버튼을 눌러주세요.
			</p>

		</div>

		<%
		if (msg != null) {
		%>
		<div class="message-box">
			<%=msg%>
		</div>
		<%
		}
		%>

		<form
			class="driver-form"
			action="${pageContext.request.contextPath}/driver/update.driver"
			method="post"
			enctype="multipart/form-data"
			onsubmit="return checkForm();">
			
			<input
				type="hidden"
				name="driver_no"
				value="<%=driver.getDriver_no()%>">

			<div class="form-section">
				<h3 class="section-title">
					프로필 사진
				</h3>
				<div class="profile-section">


					<div
						id="profilePreview"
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

						사진 없음

						<%

						}

						%>


					</div>



					<div class="profile-upload">

						<label for="profile_img">

							사진 변경

						</label>


						<input
							id="profile_img"
							type="file"
							name="profile_img"
							accept="image/*"
							onchange="previewImage(this)">

					</div>


				</div>

			</div>

			<div class="form-section">

				<h3 class="section-title">
					기본 정보
				</h3>
				<div class="form-row">


					<div class="form-group">

						<label class="form-label">

							NO.

						</label>


						<input
							class="form-control"
							type="text"
							value="<%=driver.getDriver_no()%>"
							readonly>

					</div>

					<div class="form-group">

						<label class="form-label">
							아이디
						</label>
						<input
							class="form-control"
							type="text"
							name="login_id"
							value="<%=driver.getLogin_id() == null ? "" : driver.getLogin_id()%>"
							maxlength="20"
							readonly>

					</div>
				</div>

				<div class="form-row">


					<div class="form-group">

						<label
							class="form-label"
							for="password">

							비밀번호

						</label>


						<div class="password-wrap">

							<input
								class="form-control"
								id="password"
								type="password"
								name="password"
								maxlength="30"
								placeholder="변경할 때만 입력">


							<span
								class="password-eye"
								onclick="togglePassword('password')">

								👁

							</span>

						</div>

					</div>



					<div class="form-group">

						<label
							class="form-label"
							for="password_confirm">

							비밀번호 확인

						</label>


						<div class="password-wrap">

							<input
								class="form-control"
								id="password_confirm"
								type="password"
								name="password_confirm"
								maxlength="30"
								placeholder="변경할 때만 입력">


							<span
								class="password-eye"
								onclick="togglePassword('password_confirm')">

								👁

							</span>
						</div>
					</div>

				</div>


				<div class="form-row">


					<div class="form-group">

						<label
							class="form-label"
							for="driver_nm">

							기사명
							<span class="required">*</span>

						</label>


						<input
							class="form-control"
							type="text"
							name="driver_nm"
							value="<%=driver.getDriver_nm() == null ? "" : driver.getDriver_nm()%>"
							maxlength="5"
							required>

					</div>



					<div class="form-group">

						<label
							class="form-label"
							for="driver_tel">

							연락처
							<span class="required">*</span>

						</label>


						<input
							class="form-control"
							type="text"
							name="driver_tel"
							value="<%=driver.getDriver_tel() == null ? "" : driver.getDriver_tel()%>"
							maxlength="13"
							placeholder="010-0000-0000"
							oninput="formatPhone(this)"
							required>

					</div>


				</div>


			</div>
			<div class="form-section">

				<h3 class="section-title">

					소속 및 상태

				</h3>



				<div class="form-row">
					<div class="form-group">

						<label
							class="form-label"
							for="spot_code">

							소속 지점
							<span class="required">*</span>

						</label>


						<%

						List<SpotDTO> spotList =
							(List<SpotDTO>) request.getAttribute("spotList");

						if (spotList == null) {

							spotList =
								java.util.Collections.emptyList();

						}

						%>


						<select
							class="form-control"
							name="spot_code"
							id="spot_code"
							required>


							<option value="">

								지점을 선택하세요

							</option>


							<%

							for (SpotDTO spot : spotList) {

								String spotCode =
									spot.getSpotCode();

								boolean selected =
									spotCode != null
									&& spotCode.equals(
										driver.getSpot_code()
									);

							%>


							<option
								value="<%=spotCode%>"
								<%=selected ? "selected" : ""%>>

								<%=spot.getSpotName()%>

							</option>


							<%

							}

							%>


						</select>

					</div>



					<!-- 기사 상태 -->

					<div class="form-group">

						<label class="form-label">

							기사 상태

						</label>


						<div class="status-wrap">


							<div class="status-option active">

								<input
									type="radio"
									id="status_active"
									name="driver_status"
									value="재직"
									<%="재직".equals(driver.getDriver_status()) ? "checked" : ""%>>


								<label for="status_active">

									재직

								</label>

							</div>



							<div class="status-option leave">

								<input
									type="radio"
									id="status_leave"
									name="driver_status"
									value="휴직"
									<%="휴직".equals(driver.getDriver_status()) ? "checked" : ""%>>


								<label for="status_leave">

									휴직

								</label>

							</div>



							<div class="status-option retired">

								<input
									type="radio"
									id="status_retired"
									name="driver_status"
									value="퇴사"
									<%="퇴사".equals(driver.getDriver_status()) ? "checked" : ""%>>


								<label for="status_retired">

									퇴사

								</label>

							</div>


						</div>

					</div>


				</div>


			</div>
			<div class="form-section">

				<h3 class="section-title">

					등록 정보

				</h3>


				<div class="form-row">


					<div class="form-group">

						<label class="form-label">

							등록일

						</label>


						<div class="date-display">

							<%=driver.getRegistered_at() == null
								? "-"
								: driver.getRegistered_at()%>

						</div>

					</div>



					<div class="form-group">

						<label class="form-label">

							퇴사일

						</label>


						<div class="date-display">

							<%=driver.getRetired_at() == null
								? "-"
								: driver.getRetired_at()%>

						</div>

					</div>


				</div>


			</div>
			<div class="form-buttons">


				<button
					type="button"
					class="btn btn-cancel"
					onclick="location.href='${pageContext.request.contextPath}/driver/list.driver';">

					취소

				</button>



				<button
					type="submit"
					class="btn btn-primary">

					수정

				</button>


			</div>


		</form>


	</section>


</main>



<script>

function togglePassword(inputId) {

	const input =
		document.getElementById(inputId);


	if (input.type === "password") {

		input.type = "text";

	} else {

		input.type = "password";

	}

}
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

document.addEventListener(
	"DOMContentLoaded",
	function() {

		const telInput =
			document.querySelector(
				'[name="driver_tel"]'
			);

		if (telInput) {

			formatPhone(telInput);

		}

	}
);


function checkForm() {

	const password =
		document.getElementById("password").value;

	const confirm =
		document.getElementById("password_confirm").value;

	if (password !== "") {

		if (confirm === "") {

			alert(
				"비밀번호 확인을 입력해주세요."
			);

			document
				.getElementById("password_confirm")
				.focus();

			return false;

		}


		if (password !== confirm) {

			alert(
				"비밀번호가 일치하지 않습니다."
			);

			document
				.getElementById("password_confirm")
				.focus();

			return false;

		}

	}

	const driverTel =
		document.querySelector(
			'[name="driver_tel"]'
		).value.trim();


	const driverTelRegex =
		/^010-\d{4}-\d{4}$/;


	if (!driverTelRegex.test(driverTel)) {

		alert(
			"연락처는 010-0000-0000 형식으로 입력해주세요."
		);

		document
			.querySelector('[name="driver_tel"]')
			.focus();

		return false;

	}


	return true;

}

function previewImage(input) {

	const preview =
		document.getElementById("profilePreview");


	if (!input.files || !input.files[0]) {

		return;

	}


	const file =
		input.files[0];


	if (!file.type.startsWith("image/")) {

		alert(
			"이미지 파일만 등록할 수 있습니다."
		);

		input.value = "";

		return;

	}


	const reader =
		new FileReader();


	reader.onload =
		function(e) {

			preview.classList.add(
				"has-image"
			);


			preview.innerHTML =
				'<img src="'
				+ e.target.result
				+ '" alt="프로필 미리보기">';

		};


	reader.readAsDataURL(file);

}

</script>

<!-- 	footer include 지시태그로 복사 -->
	<%@ include file="/../common/footer.jsp" %>

</body>

</html>