<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>배송관리시스템 로그인 | teamBox</title>
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css">
</head>

<body>

	<main class="login-container">
		<div class="login-wrapper">

			<div class="brand">
				<div class="brand-logo">
					<div class="logo-box" >
						<img src="${pageContext.request.contextPath}/images/teamBox-logo.png" alt="teamBox">
					</div>
				</div>
				<p>배송관리시스템에 오신 것을 환영합니다.</p>
			</div>

			<div class="login-cards">
				<section class="login-card">
					<div class="card-head">
						<div class="card-icon">⚙</div>
						<div class="card-title">
							<span class="role-label">ADMIN</span>
							<h2>관리자 로그인</h2>
							<p class="description">배송 및 시스템 전체를 관리합니다.</p>
						</div>
					</div>

					<form action="AdminLogin.delivery" method="post" class="login-form">
						<div class="input-group">
							<input type="text" name="login_id" placeholder="관리자 아이디를 입력해주세요" required>
						</div>
						<div class="input-group">
							<input type="password" name="password" placeholder="비밀번호를 입력해주세요" required>
						</div>
						<button type="submit" class="login-button">관리자 로그인</button>
					</form>
					<p class="login-help">관리자 계정으로 로그인해주세요.</p>
				</section>

				<section class="login-card driver-card">
					<div class="card-head">
						<div class="card-icon">🚚</div>
						<div class="card-title">
							<span class="role-label">DRIVER</span>
							<h2>배송기사 로그인</h2>
							<p class="description">담당 배송 및 배송현황을 확인합니다.</p>
						</div>
					</div>

					<form action="driver_login.driver" method="post" class="login-form">
						<div class="input-group">
							<input type="text" name="login_id" placeholder="배송기사 아이디를 입력해주세요" required>
						</div>
						<div class="input-group">
							<input type="password" name="password" placeholder="비밀번호를 입력해주세요" required>
						</div>
						<button type="submit" class="login-button">배송기사 로그인</button>
					</form>
					<p class="login-help">배송기사 계정으로 로그인해주세요.</p>
				</section>

			</div>
		</div>
	</main>
	<%@ include file="/../common/footer.jsp" %>
</body>
</html>