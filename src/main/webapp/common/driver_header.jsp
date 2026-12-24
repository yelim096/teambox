<%@ page pageEncoding="UTF-8"%>
<%
String pageURI = request.getRequestURI().substring(request.getContextPath().length());
String deliveryStatus = request.getParameter("status");

boolean isDashboard = pageURI.equals("/driver/index.driver");

boolean isDelivery = (pageURI.equals("/DeliveryOneDriverList.driver") && !"배송완료".equals(deliveryStatus))
		|| pageURI.equals("/DeliveryOneDriverDetail.driver") || pageURI.equals("/driverDetail.driver")
		|| pageURI.equals("/updateStatus.driver");

boolean isDeliveryDone = pageURI.equals("/DeliveryOneDriverList.driver") && "배송완료".equals(deliveryStatus);

boolean isNotice = pageURI.startsWith("/driver/notice_");
%>

<style>
.driver-header {
	width: 100%;
	height: 72px;
	display: flex;
	align-items: center;
	padding: 0 42px;
	background: #fff;
	border-bottom: 1px solid #eeeeee;
	box-sizing: border-box;
	position: relative;
	z-index: 1000;
	font-weight: 500;
}

.driver-header-logo {
	width: 190px;
	display: flex;
	align-items: center;
	flex-shrink: 0;
}

.driver-header-logo a {
	display: flex;
	align-items: center;
}

.driver-header-logo img {
	width: 150px;
	height: auto;
	display: block;
}

.driver-menu-toggle {
	width: 38px;
	height: 38px;
	display: none;
	align-items: center;
	justify-content: center;
	flex-direction: column;
	gap: 5px;
	margin-right: 12px;
	padding: 0;
	border: 0;
	background: transparent;
	cursor: pointer;
	flex-shrink: 0;
}

.driver-menu-toggle span {
	width: 22px;
	height: 2px;
	display: block;
	background: #0F172A;
	border-radius: 2px;
	transition: .2s;
}

.driver-nav {
	height: 100%;
	display: flex;
	align-items: center;
	gap: 5px;
}

.driver-menu {
	height: 100%;
	display: flex;
	align-items: center;
	padding: 0 18px;
	color: #333;
	font-size: 15px;
	font-weight: 500;
	text-decoration: none;
	position: relative;
	white-space: nowrap;
	box-sizing: border-box;
	transition: color .2s ease;
	line-height: 1.5;
}

.driver-menu:hover {
	color: #2471E6;
}

.driver-menu.active {
	color: #2471E6;
	font-weight: 700;
}

.driver-menu.active::after {
	content: "";
	position: absolute;
	left: 18px;
	right: 18px;
	bottom: 0;
	height: 3px;
	background: #2471E6;
	border-radius: 3px 3px 0 0;
}

.driver-user {
	margin-left: auto;
	display: flex;
	align-items: center;
	gap: 9px;
	padding-left: 25px;
	font-size: 14px;
	font-weight: 500;
	color: #444;
	white-space: nowrap;
}

.driver-user-icon {
	width: 30px;
	height: 30px;
	display: flex;
	align-items: center;
	justify-content: center;
}

.driver-user-icon svg {
	display: block;
}

.driver-logout {
	height: 36px;
	display: inline-flex;
	align-items: center;
	justify-content: center;
	padding: 0 16px;
	margin-left: 14px;
	border: 1px solid #2471E6;
	border-radius: 7px;
	background: #2471E6;
	color: #fff;
	font-size: 13px;
	font-weight: 600;
	font-family: inherit;
	text-decoration: none;
	white-space: nowrap;
	box-shadow: 0 2px 5px rgba(36, 113, 230, .18);
	transition: all .2s ease;
}

.driver-logout:hover {
	background: #155dcc;
	border-color: #155dcc;
	color: #fff;
	box-shadow: 0 3px 8px rgba(36, 113, 230, .28);
}

@media screen and (max-width:900px) {
	.driver-header {
		height: auto;
		min-height: 64px;
		padding: 0 18px;
		flex-wrap: wrap;
	}
	.driver-menu-toggle {
		display: flex;
	}
	.driver-header-logo {
		width: auto;
		height: 64px;
	}
	.driver-header-logo img {
		width: 120px;
	}
	.driver-nav {
		order: 3;
		width: 100%;
		height: auto;
		display: none;
		flex-direction: column;
		align-items: stretch;
		gap: 0;
		margin: 0 -18px;
		padding: 6px 18px 12px;
		border-top: 1px solid #EEF2F6;
		background: #fff;
	}
	.driver-nav.open {
		display: flex;
	}
	.driver-menu {
		width: 100%;
		height: 46px;
		padding: 0 14px;
		border-radius: 6px;
		font-size: 14px;
	}
	.driver-menu:hover {
		background: #F8FBFF;
	}
	.driver-menu.active {
		background: #F1F6FF;
		color: #2471E6;
	}
	.driver-menu.active::after {
		left: 0;
		right: auto;
		top: 10px;
		bottom: 10px;
		width: 3px;
		height: auto;
		border-radius: 0 3px 3px 0;
	}
	.driver-user {
		margin-left: auto;
		padding-left: 10px;
	}
	.driver-user-name {
		display: none;
	}
	.driver-logout {
		margin-left: 5px;
	}
	.driver-menu-toggle.open span:nth-child(1) {
		transform: translateY(7px) rotate(45deg);
	}
	.driver-menu-toggle.open span:nth-child(2) {
		opacity: 0;
	}
	.driver-menu-toggle.open span:nth-child(3) {
		transform: translateY(-7px) rotate(-45deg);
	}
}

@media screen and (max-width:520px) {
	.driver-header {
		padding: 0 12px;
	}
	.driver-menu-toggle {
		margin-right: 8px;
	}
	.driver-nav {
		margin: 0 -12px;
		padding: 6px 12px 12px;
	}
	.driver-header-logo img {
		width: 110px;
	}
	.driver-logout {
		height: 34px;
		padding: 0 11px;
		font-size: 12px;
	}
}
</style>

<header class="driver-header">

	<!-- 햄버거 -->
	<button type="button" class="driver-menu-toggle" id="driverMenuToggle"
		aria-label="메뉴 열기" aria-expanded="false">
		<span></span> <span></span> <span></span>
	</button>

	<!-- 로고 -->
	<div class="driver-header-logo">
		<a href="${pageContext.request.contextPath}/driver/index.driver">
			<img src="${pageContext.request.contextPath}/images/teamBox-logo.png"
			alt="teamBox">
		</a>
	</div>

	<!-- 메뉴 -->
	<nav class="driver-nav" id="driverNav">

		<a href="${pageContext.request.contextPath}/driver/index.driver"
			class="driver-menu <%=isDashboard ? "active" : ""%>"> 오늘의배송 </a> <a
			href="${pageContext.request.contextPath}/DeliveryOneDriverList.driver"
			class="driver-menu <%=isDelivery ? "active" : ""%>"> 배송 목록 </a> <a
			href="${pageContext.request.contextPath}/DeliveryOneDriverList.driver?status=배송완료"
			class="driver-menu <%=isDeliveryDone ? "active" : ""%>"> 배송 완료 </a> <a
			href="${pageContext.request.contextPath}/driver/notice_list"
			class="driver-menu <%=isNotice ? "active" : ""%>"> 공지사항 </a>

	</nav>

	<!-- 기사 정보 -->
	<div class="driver-user">
		<span class="driver-user-name">${sessionScope.loginName} 기사님</span> <a
			href="${pageContext.request.contextPath}/driver/myinfo.driver"
			class="driver-user-icon" title="내 정보"> <svg width="27"
				height="27" viewBox="0 0 24 24" fill="none"
				xmlns="http://www.w3.org/2000/svg">
			<circle cx="12" cy="12" r="9.5" stroke="#2471E6" stroke-width="1.7" />
			<circle cx="12" cy="9" r="2.7" stroke="#2471E6" stroke-width="1.7" />
			<path
					d="M6.8 18.5C7.7 15.7 9.4 14.2 12 14.2C14.6 14.2 16.3 15.7 17.2 18.5"
					stroke="#2471E6" stroke-width="1.7" stroke-linecap="round" />
		</svg>
		</a> <a href="${pageContext.request.contextPath}/login.jsp"
			class="driver-logout">로그아웃</a>
	</div>

</header>

<script>
	(function() {
		const toggle = document.getElementById("driverMenuToggle");
		const nav = document.getElementById("driverNav");

		if (!toggle || !nav) {
			return;
		}

		toggle.addEventListener("click", function() {
			const opened = nav.classList.toggle("open");
			toggle.classList.toggle("open", opened);
			toggle.setAttribute("aria-expanded", opened);
		});

		const menuItems = nav.querySelectorAll(".driver-menu");

		menuItems.forEach(function(item) {
			item.addEventListener("click", function() {
				nav.classList.remove("open");
				toggle.classList.remove("open");
				toggle.setAttribute("aria-expanded", "false");
			});
		});
	})();
</script>