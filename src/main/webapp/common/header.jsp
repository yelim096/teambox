<%@ page pageEncoding="UTF-8"%>
<%
String pageURI = request.getRequestURI().substring(request.getContextPath().length());

boolean isDashboard = pageURI.equals("/delivery_Index.delivery") || pageURI.endsWith("/main.jsp");

boolean isSpot = pageURI.startsWith("/spot/");

boolean isDelivery = pageURI.equals("/DeliveryList.delivery") || pageURI.equals("/DeliveryCreate.delivery")
		|| pageURI.equals("/delivery_detail.delivery") || pageURI.equals("/delivery_update.delivery")
		|| pageURI.equals("/history_update.delivery") || pageURI.equals("/history_insert.delivery")
		|| pageURI.equals("/delivery_delete.delivery") || pageURI.equals("/history_delete.delivery");

boolean isDriver = pageURI.startsWith("/driver/");
boolean isNotice = pageURI.startsWith("/notice/");
%>
<style>
@import
	url("https://cdn.jsdelivr.net/gh/sunn-us/SUIT/fonts/static/woff2/SUIT.css")
	;

.admin-header {
	width: 100%;
	height: 72px;
	display: flex;
	align-items: center;
	padding: 0 42px;
	background: #fff;
	border-bottom: 1px solid #eee;
	box-sizing: border-box;
	position: relative;
	z-index: 1000;
	font-family: "SUIT", "Noto Sans KR", sans-serif;
	font-weight: 500
}

.admin-menu-toggle {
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
	flex-shrink: 0
}

.admin-menu-toggle span {
	width: 22px;
	height: 2px;
	display: block;
	background: #0F172A;
	border-radius: 2px;
	transition: .2s
}

.header-logo {
	width: 190px;
	display: flex;
	align-items: center;
	flex-shrink: 0
}

.header-logo a {
	display: flex;
	align-items: center
}

.header-logo img {
	width: 150px;
	height: auto;
	display: block
}

.admin-nav {
	height: 100%;
	display: flex;
	align-items: center;
	gap: 5px
}

.menu-group {
	height: 100%;
	display: flex;
	align-items: center;
	position: relative
}

.main-menu {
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
	transition: color .2s ease
}

.main-menu:hover {
	color: #2471E6
}

.main-menu.active {
	color: #2471E6;
	font-weight: 700
}

.main-menu.active::after {
	content: "";
	position: absolute;
	left: 18px;
	right: 18px;
	bottom: 0;
	height: 3px;
	background: #2471E6;
	border-radius: 3px 3px 0 0
}

.sub-menu {
	position: absolute;
	top: 72px;
	left: 0;
	width: 180px;
	padding: 7px 0;
	background: #fff;
	border: 1px solid #eee;
	border-radius: 0 0 8px 8px;
	box-shadow: 0 6px 18px rgba(0, 0, 0, .08);
	display: none
}

.menu-group:hover .sub-menu {
	display: block
}

.sub-menu a {
	display: block;
	padding: 11px 18px;
	color: #555;
	font-size: 14px;
	font-weight: 400;
	text-decoration: none;
	white-space: nowrap;
	transition: .15s
}

.sub-menu a:hover, .sub-menu a.active {
	background: #F5F8FF;
	color: #2471E6
}

.sub-menu a.active {
	font-weight: 600
}

.admin-user {
	margin-left: auto;
	display: flex;
	align-items: center;
	gap: 9px;
	padding-left: 25px;
	color: #444;
	font-size: 14px;
	font-weight: 500;
	white-space: nowrap
}

.admin-icon {
	width: 30px;
	height: 30px;
	display: flex;
	align-items: center;
	justify-content: center
}

.admin-icon svg {
	display: block
}

.logout-btn {
	height: 36px;
	display: inline-flex;
	align-items: center;
	justify-content: center;
	padding: 0 16px;
	margin-left: 14px;
	background: #2471E6;
	border: 1px solid #2471E6;
	border-radius: 7px;
	color: #fff;
	font-size: 13px;
	font-weight: 600;
	font-family: inherit;
	text-decoration: none;
	white-space: nowrap;
	box-shadow: 0 2px 5px rgba(36, 113, 230, .18);
	transition: .2s
}

.logout-btn:hover {
	background: #155DCC;
	border-color: #155DCC;
	color: #fff;
	box-shadow: 0 3px 8px rgba(36, 113, 230, .28)
}

@media screen and (max-width:1100px) {
	.admin-header {
		padding: 0 25px
	}
	.header-logo {
		width: 155px
	}
	.header-logo img {
		width: 135px
	}
	.main-menu {
		padding: 0 13px;
		font-size: 14px
	}
	.main-menu.active::after {
		left: 13px;
		right: 13px
	}
}

@media screen and (max-width:900px) {
	.admin-header {
		height: auto;
		min-height: 64px;
		padding: 0 18px;
		flex-wrap: wrap
	}
	.admin-menu-toggle {
		display: flex
	}
	.header-logo {
		width: auto;
		height: 64px
	}
	.header-logo img {
		width: 120px
	}
	.admin-nav {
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
		background: #fff
	}
	.admin-nav.open {
		display: flex
	}
	.menu-group {
		width: 100%;
		height: auto;
		display: block
	}
	.main-menu {
		width: 100%;
		height: 46px;
		padding: 0 14px;
		border-radius: 6px;
		font-size: 14px
	}
	.main-menu:hover {
		background: #F8FBFF
	}
	.main-menu.active {
		background: #F1F6FF;
		color: #2471E6
	}
	.main-menu.active::after {
		left: 0;
		right: auto;
		top: 10px;
		bottom: 10px;
		width: 3px;
		height: auto;
		border-radius: 0 3px 3px 0
	}
	.sub-menu {
		position: static;
		width: 100%;
		padding: 0 0 4px 20px;
		border: 0;
		border-radius: 0;
		box-shadow: none;
		background: #fff;
		display: none
	}
	.menu-group.open .sub-menu {
		display: block
	}
	.menu-group:hover .sub-menu {
		display: none
	}
	.menu-group.open:hover .sub-menu {
		display: block
	}
	.sub-menu a {
		height: 40px;
		display: flex;
		align-items: center;
		padding: 0 14px;
		border-radius: 6px;
		font-size: 13px
	}
	.admin-user {
		margin-left: auto;
		padding-left: 10px
	}
	.admin-name {
		display: none
	}
	.logout-btn {
		margin-left: 5px
	}
	.admin-menu-toggle.open span:nth-child(1) {
		transform: translateY(7px) rotate(45deg)
	}
	.admin-menu-toggle.open span:nth-child(2) {
		opacity: 0
	}
	.admin-menu-toggle.open span:nth-child(3) {
		transform: translateY(-7px) rotate(-45deg)
	}
}

@media screen and (max-width:520px) {
	.admin-header {
		padding: 0 12px
	}
	.admin-menu-toggle {
		margin-right: 8px
	}
	.admin-nav {
		margin: 0 -12px;
		padding: 6px 12px 12px
	}
	.header-logo img {
		width: 110px
	}
	.admin-icon {
		display: none
	}
	.logout-btn {
		height: 34px;
		padding: 0 11px;
		font-size: 12px
	}
}
</style>

<header class="admin-header">
	<button type="button" class="admin-menu-toggle" id="adminMenuToggle"
		aria-label="메뉴 열기" aria-expanded="false">
		<span></span><span></span><span></span>
	</button>
	<div class="header-logo">
		<a href="${pageContext.request.contextPath}/delivery_Index.delivery">
			<img src="${pageContext.request.contextPath}/images/teamBox-logo.png"
			alt="teamBox">
		</a>
	</div>
	<nav class="admin-nav" id="adminNav">
		<a href="${pageContext.request.contextPath}/delivery_Index.delivery"
			class="main-menu <%=isDashboard ? "active" : ""%>">대시보드</a>
		<div class="menu-group">
			<a href="${pageContext.request.contextPath}/spot/spot_list"
				class="main-menu <%=isSpot ? "active" : ""%>">지점관리</a>
			<div class="sub-menu">
				<a href="${pageContext.request.contextPath}/spot/spot_list"
					class="<%=pageURI.equals("/spot/spot_list") ? "active" : ""%>">지점
					목록</a> <a href="${pageContext.request.contextPath}/spot/spot_create"
					class="<%=pageURI.contains("/spot/spot_create") ? "active" : ""%>">지점
					등록</a>
			</div>
		</div>
		<div class="menu-group">
			<a href="${pageContext.request.contextPath}/DeliveryList.delivery"
				class="main-menu <%=isDelivery ? "active" : ""%>">배송관리</a>
			<div class="sub-menu">
				<a href="${pageContext.request.contextPath}/DeliveryList.delivery"
					class="<%=pageURI.equals("/DeliveryList.delivery") ? "active" : ""%>">배송
					목록</a> <a
					href="${pageContext.request.contextPath}/DeliveryCreate.delivery"
					class="<%=pageURI.equals("/DeliveryCreate.delivery") ? "active" : ""%>">배송
					등록</a>
			</div>
		</div>
		<div class="menu-group">
			<a href="${pageContext.request.contextPath}/driver/list.driver"
				class="main-menu <%=isDriver ? "active" : ""%>">배송기사 관리</a>
			<div class="sub-menu">
				<a href="${pageContext.request.contextPath}/driver/list.driver"
					class="<%=pageURI.contains("/driver/list") ? "active" : ""%>">기사
					목록</a> <a
					href="${pageContext.request.contextPath}/driver/create.driver"
					class="<%=pageURI.contains("/driver/create") ? "active" : ""%>">기사
					등록</a>
			</div>
		</div>
		<div class="menu-group">
			<a href="${pageContext.request.contextPath}/notice/notice_list"
				class="main-menu <%=isNotice ? "active" : ""%>">공지사항</a>
			<div class="sub-menu">
				<a href="${pageContext.request.contextPath}/notice/notice_list"
					class="<%=pageURI.contains("/notice/notice_list") ? "active" : ""%>">공지사항
					목록</a> <a
					href="${pageContext.request.contextPath}/notice/notice_create"
					class="<%=pageURI.contains("/notice/notice_create") ? "active" : ""%>">공지사항
					등록</a>
			</div>
		</div>
	</nav>
	<div class="admin-user">
		<span class="admin-name">${loginName}님</span> <span class="admin-icon">
			<svg width="27" height="27" viewBox="0 0 24 24" fill="none"
				xmlns="http://www.w3.org/2000/svg">
				<circle cx="12" cy="12" r="9.5" stroke="#2471E6" stroke-width="1.7" />
				<circle cx="12" cy="9" r="2.7" stroke="#2471E6" stroke-width="1.7" />
				<path
					d="M6.8 18.5C7.7 15.7 9.4 14.2 12 14.2C14.6 14.2 16.3 15.7 17.2 18.5"
					stroke="#2471E6" stroke-width="1.7" stroke-linecap="round" />
			</svg>
		</span> <a href="${pageContext.request.contextPath}/logout.delivery"
			class="logout-btn">로그아웃</a>
	</div>
</header>

<script>
	(function() {
		const toggle = document.getElementById("adminMenuToggle");
		const nav = document.getElementById("adminNav");
		if (!toggle || !nav)
			return;

		toggle.addEventListener("click", function() {
			const opened = nav.classList.toggle("open");
			toggle.classList.toggle("open", opened);
			toggle.setAttribute("aria-expanded", opened);
		});

		const groups = nav.querySelectorAll(".menu-group");
		groups.forEach(function(group) {
			const mainMenu = group.querySelector(".main-menu");
			const subMenu = group.querySelector(".sub-menu");
			if (!mainMenu || !subMenu)
				return;

			mainMenu.addEventListener("click", function(e) {
				if (window.innerWidth <= 900) {
					e.preventDefault();
					groups.forEach(function(other) {
						if (other !== group)
							other.classList.remove("open");
					});
					group.classList.toggle("open");
				}
			});
		});

		const subLinks = nav.querySelectorAll(".sub-menu a");
		subLinks.forEach(function(link) {
			link.addEventListener("click", function() {
				nav.classList.remove("open");
				toggle.classList.remove("open");
				toggle.setAttribute("aria-expanded", "false");
			});
		});
	})();
</script>