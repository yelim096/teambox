<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<%@ page import="java.util.List"%>
<%@ page import="com.driver.DriverDTO"%>
<%@ page import="com.delivery.PageInfo"%>

<!DOCTYPE html>
<html lang="ko">

<head>

<meta charset="UTF-8">

<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>배송기사 관리</title>
<%@ include file="/../common/header.jsp"%>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/delivery/dr_List.css">

</head>


<body>
	<!-- 본문 -->
	<main class="driver-container">
		<!-- 페이지 제목 -->

		<div class="page-header">
			<h1>배송기사 관리</h1>
			<p>등록된 배송기사 정보를 조회하고 관리할 수 있습니다.</p>
		</div>



		<!-- 배송기사 카드 -->

		<section class="driver-card">
			<!-- 카드 헤더 -->
			<div class="card-header">
				<div class="card-title">
					<h2>배송기사 목록</h2>
					<p class="search-count">
						조회된 배송기사 <strong>${listCount}</strong>명
					</p>
				</div>


				<!-- 버튼 -->
				<div class="card-buttons">

					<!-- 기사 등록 -->
					<a href="${pageContext.request.contextPath}/driver/create.driver"
						class="btn btn-primary" style= "text-decoration:none;"> 기사 등록 </a>


					<!-- 선택 삭제 -->
					<button type="button" class="btn btn-danger"
						onclick="deleteSelectedDrivers()">선택 삭제</button>
				</div>
			</div>



			<!-- 검색  -->

			<div class="search-area">
				<form method="get"
					action="${pageContext.request.contextPath}/driver/list.driver" class="search-form">


					<div class="search-item">
						<label for="keyword"> 검색 </label> <input type="text" id="keyword"
							name="keyword" value="${param.keyword}"
							placeholder="기사명 또는 아이디 검색">
					</div>



					<div class="search-item">
						<label for="status"> 상태 </label> 
						<select id="status" name="status" onchange="this.form.submit()">
							<option value="">전체 상태</option>
							<option value="재직" ${param.status == '재직' ? 'selected' : ''}>재직</option>

							<option value="휴직" ${param.status == '휴직' ? 'selected' : ''}>휴직</option>

							<option value="퇴사" ${param.status == '퇴사' ? 'selected' : ''}>퇴사</option>
						</select>

					</div>



					<button type="submit" class="search-button">검색</button>

					<button type="button" class="reset-button"
						onclick="location.href='${pageContext.request.contextPath}/driver/list.driver'">초기화</button>
				</form>
			</div>



			<!-- 테이블 -->

			<div class="table-area">
				<table class="driver-table">
					<colgroup>
						<col class="check-col">
						<col class="photo-col">
						<col class="driver-no-col">
						<col class="name-col">
						<col class="tel-col">
						<col class="status-col">
						<col class="spot-col">
						<col class="date-col">
						<col class="manage-col">
					</colgroup>
					<thead>
						<tr>
							<th><input type="checkbox" id="checkAll" onclick="checkAllDrivers(this)"></th>
							<th>사진</th>
							<th>기사번호</th>
							<th>기사명</th>
							<th>연락처</th>
							<th>상태</th>
							<th>소속 지점</th>
							<th>등록일</th>
							<th>관리</th>
						</tr>
					</thead>
					<tbody>
						<% List<DriverDTO> driverList = (List<DriverDTO>) request.getAttribute("driverList"); %>
						<%
						if (driverList != null && !driverList.isEmpty()) {
							for (DriverDTO driver : driverList) {
						%>
						<tr>
							<td><input type="checkbox" name="driver_no" value="<%=driver.getDriver_no()%>"></td>
							<td>
								<%
								if (driver.getSaved_name() != null && !driver.getSaved_name().isEmpty()) {
								%> <img class="driver-photo" src="${pageContext.request.contextPath}/driverImages/
								<%=driver.getSaved_name()%>"
								alt="프로필 사진"> <%
							 } else {
							 %> <span class="no-photo"> 사진 없음 </span> <%
							 }
							 %>
							</td>

							<td><%=driver.getDriver_no()%></td>
							<td class="driver-name"><%=driver.getDriver_nm()%></td>
							<td><%=driver.getDriver_tel()%></td>

							<td>
								<%
								String status = driver.getDriver_status();

								if ("재직".equals(status)) {
								%> <span class="status active"> 재직 </span> <%
								 } else if ("휴직".equals(status)) {
								 %> <span class="status leave"> 휴직 </span> <%
								 } else if ("퇴사".equals(status)) {
								 %> <span class="status retired"> 퇴사 </span>

								<%
								} else {
								%> <span class="status"> - </span> <%
								 }
							    %>

							</td>

							<td>
								<%
								String spotName = driver.getSpot_name();
								if (spotName == null || spotName.trim().isEmpty()) {
								%> - <%
								} else {
								%> <%=spotName%> <%
								 }
								 %>
							</td>

							<td class="registered-date"><%=driver.getRegistered_at()%></td>
							<td><a class="edit-link"
								href="${pageContext.request.contextPath}/driver/update.driver?driver_no=<%=driver.getDriver_no()%>">
								수정 </a></td>
						</tr>


						<%
						}

						} else {
						%>

						<tr class="empty-row">
							<td colspan="9">등록된 배송기사가 없습니다.</td>
						</tr>

						<%
						}
						%>
					</tbody>
				</table>
			</div>



		<!-- 페이징 -->
<%
    PageInfo pageInfo = (PageInfo) request.getAttribute("pageInfo");
    if (pageInfo != null) {
%>

<div class="pagination">

    <!-- 이전 페이지 -->
    <%
        if (pageInfo.getPage() <= 1) {
    %>

        <span class="page-btn arrow disabled">&lt;</span>

    <%
        } else {
    %>

        <a class="page-btn arrow"
           href="${pageContext.request.contextPath}/driver/list.driver?page=<%=pageInfo.getPage() - 1%>&keyword=<%=request.getAttribute("keyword") != null ? request.getAttribute("keyword") : ""%>&status=<%=request.getAttribute("status") != null ? request.getAttribute("status") : ""%>">
            &lt;
        </a>

    <%
        }
    %>


    <!-- 페이지 번호 -->
    <%
        for (int p = pageInfo.getStartPage();
             p <= pageInfo.getEndPage();
             p++) {
    %>

        <%
            if (p == pageInfo.getPage()) {
        %>

            <span class="page-btn active">
                <%=p%>
            </span>

        <%
            } else {
        %>

            <a class="page-btn"
               href="${pageContext.request.contextPath}/driver/list.driver?page=<%=p%>&keyword=<%=request.getAttribute("keyword") != null ? request.getAttribute("keyword") : ""%>&status=<%=request.getAttribute("status") != null ? request.getAttribute("status") : ""%>">
                <%=p%>
            </a>

        <%
            }
        %>

    <%
        }
    %>


    <!-- 다음 페이지 -->
    <%
        if (pageInfo.getPage() >= pageInfo.getMaxPage()) {
    %>

        <span class="page-btn arrow disabled">&gt;</span>

    <%
        } else {
    %>

        <a class="page-btn arrow"
           href="${pageContext.request.contextPath}/driver/list.driver?page=<%=pageInfo.getPage() + 1%>&keyword=<%=request.getAttribute("keyword") != null ? request.getAttribute("keyword") : ""%>&status=<%=request.getAttribute("status") != null ? request.getAttribute("status") : ""%>">
            &gt;
        </a>

    <%
        }
    %>

</div>

<%
    }
%>
		</section>

	</main>



	<script>
		/* 전체 선택 */

		function checkAllDrivers(checkAll) {

			const checkboxes = document
					.querySelectorAll('input[name="driver_no"]');

			checkboxes.forEach(function(checkbox) {

				checkbox.checked = checkAll.checked;

			});

		}

		/* 선택된 기사 */

		function getSelectedDrivers() {

			const selected = document
					.querySelectorAll('input[name="driver_no"]:checked');

			const driverNos = [];

			selected.forEach(function(item) {

				driverNos.push(item.value);

			});

			return driverNos;

		}

		/* 선택 삭제 */

		function deleteSelectedDrivers() {

			const driverNos = getSelectedDrivers();

			if (driverNos.length === 0) {

				alert("삭제할 배송기사를 선택해주세요.");

				return;

			}

			if (!confirm("선택한 배송기사를 삭제하시겠습니까?")) {

				return;

			}

			const form = document.createElement("form");

			form.method = "post";

			form.action = "${pageContext.request.contextPath}/driver/delete.driver";

			driverNos.forEach(function(driverNo) {

				const input = document.createElement("input");

				input.type = "hidden";

				input.name = "driver_no";

				input.value = driverNo;

				form.appendChild(input);

			});

			document.body.appendChild(form);

			form.submit();

		}
	</script>
	<!-- 	footer include 지시태그로 복사 -->
	<%@ include file="/../common/footer.jsp"%>

</body>

</html>
