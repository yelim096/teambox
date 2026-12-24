<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8" isELIgnored="false"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<div class="ajax-content" data-total-count="${totalListCnt}">

	<div class="table-wrap">
		<table class="spot-table">
			<thead>
				<tr>
					<th class="code-col">지점 코드</th>
					<th class="name-col">지점명</th>
					<th class="manager-col">지점장</th>
					<th class="phone-col">연락처</th>
					<th class="address-col">주소</th>
					<th class="date-col">등록일</th>
					<th class="status-col">상태</th>
				</tr>
			</thead>

			<tbody>
				<c:choose>
					<c:when test="${empty spotList}">
						<tr>
							<td colspan="7" class="empty"><span
								class="material-symbols-rounded">apartment</span> <c:choose>
									<c:when test="${not empty keyword || not empty status}">
										<p>조건에 맞는 지점이 없습니다.</p>
									</c:when>
									<c:otherwise>
										<p>등록된 지점이 없습니다.</p>
									</c:otherwise>
								</c:choose></td>
						</tr>
					</c:when>

					<c:otherwise>
						<c:forEach items="${spotList}" var="spot">
							<tr class="click-row" onclick="spotDetail(${spot.sid})">

								<td class="code-cell">${spot.spotCode}</td>
								<td class="name-cell">${spot.spotName}</td>
								<td>${spot.manager}</td>
								<td>${spot.phone}</td>

								<td class="address-cell" title="${spot.address}">
									${spot.address}</td>

								<td class="date-cell">${spot.regDate}</td>

								<td><c:choose>
										<c:when test="${spot.status == 'Y'}">
											<span class="badge badge-use">사용</span>
										</c:when>
										<c:otherwise>
											<span class="badge badge-stop">사용중지</span>
										</c:otherwise>
									</c:choose></td>
							</tr>
						</c:forEach>
					</c:otherwise>
				</c:choose>
			</tbody>
		</table>
	</div>

	<c:if test="${maxPage > 0}">
		<div class="pagination">

			<c:if test="${currentPage > 1}">
				<button type="button" class="page-btn arrow"
					onclick="loadSpotPage(${currentPage - 1})">
					<span class="material-symbols-rounded">chevron_left</span>
				</button>
			</c:if>

			<c:forEach var="pageNum" begin="${startPage}" end="${endPage}">

				<c:choose>
					<c:when test="${pageNum == currentPage}">
						<button type="button" class="page-btn active" disabled>${pageNum}</button>
					</c:when>

					<c:otherwise>
						<button type="button" class="page-btn"
							onclick="loadSpotPage(${pageNum})">${pageNum}</button>
					</c:otherwise>
				</c:choose>
			</c:forEach>

			<c:if test="${currentPage < maxPage}">
				<button type="button" class="page-btn arrow"
					onclick="loadSpotPage(${currentPage + 1})">
					<span class="material-symbols-rounded">chevron_right</span>
				</button>
			</c:if>

		</div>
	</c:if>
</div>