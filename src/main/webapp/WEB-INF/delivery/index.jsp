<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<%@ page import="java.time.LocalDate"%>
<%@ page import="java.time.format.DateTimeFormatter"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<%
LocalDate today = LocalDate.now();

String[] days = {"월", "화", "수", "목", "금", "토", "일"};

String todayDate = today.format(DateTimeFormatter.ofPattern("yyyy.MM.dd")) + " ("
		+ days[today.getDayOfWeek().getValue() - 1] + ")";
%>

<!DOCTYPE html>

<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>TEAMBOX 배송관리시스템 - 대시보드</title>
<%@ include file="/../common/header.jsp"%>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/delivery/index.css">
</head>
<body>
	<main class="main-container">
		<section class="welcome-section">
			<div>
				<h1 class="welcome-title">안녕하세요, ${loginName }님!</h1>
				<p class="welcome-subtitle">시스템 현황을 한 눈에 확인하고 관리하세요.</p>
			</div>
			<div class="date-display">
				<%=todayDate%>
			</div>
		</section>
		<section class="summary-cards">
			<article class="card">
				<div class="card-label">배송 준비</div>
				<div class="card-value ready-color">${deliveryReady}건</div>
			</article>
			<article class="card">
				<div class="card-label">배송 중</div>
				<div class="card-value ing-color">${deliveryIng}건</div>
			</article>
			<article class="card">
				<div class="card-label">배송 완료</div>
				<div class="card-value complete-color">${deliveryComplete}건</div>
			</article>
			<article class="card">
				<div class="card-label">등록 기사</div>
				<div class="card-value total-color">${driverTotal}명</div>
			</article>
			<article class="card">
				<div class="card-label">지점 수</div>
				<div class="card-value spot-color">${spotTotal}개</div>
			</article>
		</section>
		<section class="dashboard-grid">
			<article class="widget">
				<div class="widget-header">
					<h2 class="widget-title">최근 배송 이력</h2>
					<a href="${pageContext.request.contextPath}/DeliveryList.delivery"
						class="btn-view-all"> 전체보기 > </a>
				</div>
				<div class="recent-history">
					<c:choose>
						<c:when test="${not empty recentHistory}">
							<c:forEach var="history" items="${recentHistory}"
								varStatus="status">
								<div class="history-item">
									<div class="history-top">
										<span class="history-did"> ${history.did} </span> <span
											class="history-status
                                        ${history.statuses == '배송완료' ? 'complete' : history.statuses == '배송중' ? 'ing' : 'ready'}">
											${history.statuses} </span>
									</div>
									<div class="history-bottom">
										<span> ${history.driver_nm} </span> <span>${history.branch}
										</span> <span> ${history.dt} </span>
									</div>
								</div>
							</c:forEach>
						</c:when>
						<c:otherwise>
							<div class="history-empty">최근 배송 이력이 없습니다.</div>
						</c:otherwise>
					</c:choose>
				</div>
			</article>
			<article class="widget">
				<h2 class="widget-title">전체 배송 현황</h2>
				<div class="delivery-chart-wrap">
					<div class="donut-area">
						<div id="donutchart"></div>
						<div class="donut-center">
							<span> 전체 배송 </span> <strong> ${deliveryReady + deliveryIng + deliveryComplete}</strong>
							<small> 건 </small>
						</div>
					</div>
					<div class="delivery-status">
						<div class="status-item">
							<div class="status-name">
								<span class="status-dot ready"> </span> 배송준비중
							</div>
							<strong> ${deliveryReady}건 </strong>
						</div>
						<div class="status-item">
							<div class="status-name">
								<span class="status-dot ing"> </span> 배송중
							</div>
							<strong> ${deliveryIng}건 </strong>
						</div>
						<div class="status-item">
							<div class="status-name">
								<span class="status-dot complete"> </span> 배송완료
							</div>
							<strong> ${deliveryComplete}건 </strong>
						</div>
					</div>
				</div>
			</article>
			<article class="widget branch-delivery-widget">
				<div class="widget-header">
					<h2 class="widget-title">지점별 배송 현황</h2>
				</div>
				<table class="data-table">
					<thead>
						<tr>
							<th>지점명</th>
							<th class="text-right">상품준비중</th>
							<th class="text-right">배송준비중</th>
							<th class="text-right">배송중</th>
							<th class="text-right">배송완료</th>
							<th class="text-right">총 건수</th>
						</tr>
					</thead>
					<tbody>
						<c:choose>
							<c:when test="${not empty branchDeliveryStatus}">
								<c:forEach var="branch" items="${branchDeliveryStatus}">
									<tr>
										<td>${branch.branch}</td>
										<td class="text-right">${branch.productReadyCount}</td>
										<td class="text-right">${branch.readyCount}</td>
										<td class="text-right">${branch.ingCount}</td>
										<td class="text-right">${branch.completeCount}</td>
										<td class="text-right">${branch.totalCount}</td>
									</tr>
								</c:forEach>
							</c:when>
							<c:otherwise>
								<tr>
									<td colspan="6" style="text-align: center; color: #999;">
										지점별 배송 데이터가 없습니다.</td>
								</tr>
							</c:otherwise>
						</c:choose>
					</tbody>
				</table>

    <div class="branch-view-all">

        <a href="${pageContext.request.contextPath}/spot/spot_list"
           class="btn-view-all">
            전체 지점 보기 &gt;
        </a>

    </div>

</article>

</article>
		</section>
	</main>
	<script type="text/javascript"
		src="https://www.gstatic.com/charts/loader.js">
	</script>
	<script type="text/javascript">
		google.charts.load("current", {
		    packages: ["corechart"]
		});
		google.charts.setOnLoadCallback(drawChart);
	function drawChart() {
    var data = google.visualization.arrayToDataTable([
            ['상태', '배송 건수'],
            ['배송준비중', ${deliveryReady}],
            ['배송중', ${deliveryIng}],
            ['배송완료', ${deliveryComplete}]
        ]);
    var options = {
        /* 도넛 두께 */
        pieHole: 0.68,
        /* 기본 범례 제거 */
        legend: {position: 'none' },
        /* 차트 안 글자 제거 */
        pieSliceText: 'none',
        /* 배경 투명 */
        backgroundColor: 'transparent',
        /* 차트 영역 */
        chartArea: { width: '95%', height: '95%' },
        /* teamBox 색상 */
        colors: [
            '#A9C4F5',
            '#2471E6',
            '#75C9B5'
        ],
        /* 테두리 */
        pieSliceBorderColor: '#ffffff',
        /* 기본 Google tooltip 제거 */
        tooltip: {
            trigger: 'none',
            text: 'value'
        }
    };
    /* 차트 생성 */
    var chart = new google.visualization.PieChart( document.getElementById('donutchart') );
    chart.draw(data, options);
    /* 마우스 오버 사용자 툴팁 */
    let gTags = document.querySelectorAll("#donutchart svg");
    for (let i = 0; i < gTags.length; i++) {
        gTags[i].addEventListener(
            "mouseover",
            function(e) {
                /* 기존 tooltip 제거 */
                let delTag = document.getElementById("msg");
                if (delTag != null && delTag != undefined) {
                    delTag.remove();
                }
                /* 현재 slice */
                let targetTag = e.target.parentElement;
                /* tooltip 생성 */
                let msg = document.createElement("span");
                msg.setAttribute( "id", "msg" );
                /* 배송 상태 */
                switch(targetTag.logicalname) {
                    case "slice#0": msg.innerHTML = "배송준비중<br>"+ ${deliveryReady}+ "건"; break;
                    case "slice#1": msg.innerHTML = "배송중<br>" + ${deliveryIng} + "건"; break;
                    default: msg.innerHTML = "배송완료<br>" + ${deliveryComplete} + "건";
                }
                /* tooltip 위치 */
                msg.setAttribute("style", "position:absolute;" + "top:"+ (e.clientY + 12)+ "px;" + "left:" + (e.clientX + 12) + "px;");
                document.body.append(msg);
            }
        );
        /* 마우스가 차트 밖으로 나갔을 때 */
        gTags[i].addEventListener("mouseleave",
            function(e) {
                let delTag = document.getElementById("msg");
                if (delTag != null && delTag != undefined) {
                    delTag.remove();
                }
            }
        );
    }
}
</script>
	<%@ include file="/../common/footer.jsp"%>
</body>
</html>
