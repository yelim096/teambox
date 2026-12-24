<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8" isELIgnored="false"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<div class="ajax-content" data-total-count="${totalListCnt}">
	<div class="table-wrap">
		<table class="notice-table">
			<thead>
				<tr>
					<th class="type-col">구분</th>
					<th class="title-col">제목</th>
					<th>내용</th>
					<th class="admin-col">작성자</th>
					<th class="date-col">작성일</th>
				</tr>
			</thead>

			<tbody>
				<c:choose>
					<c:when test="${empty noticeList}">
						<tr>
							<td colspan="5" class="empty"><span
								class="material-symbols-rounded">campaign</span> <c:choose>
									<c:when test="${not empty keyword}">
										<p>검색 결과가 없습니다.</p>
									</c:when>
									<c:otherwise>
										<p>등록된 공지사항이 없습니다.</p>
									</c:otherwise>
								</c:choose></td>
						</tr>
					</c:when>

					<c:otherwise>
						<c:forEach var="notice" items="${noticeList}">
							<tr class="click-row" onclick="noticeDetail(${notice.nid})">

								<td><c:choose>
										<c:when test="${notice.important == 'Y'}">
											<span class="badge badge-important">중요</span>
										</c:when>
										<c:otherwise>
											${notice.nid}
										</c:otherwise>
									</c:choose></td>

								<td class="title-cell">${notice.title}</td>
								<td class="content-cell">${notice.content}</td>
								<td>${notice.admin}</td>
								<td class="date-cell">${notice.createday}</td>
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
					onclick="loadNoticePage(${currentPage - 1})">
					<span class="material-symbols-rounded"><</span>
				</button>
			</c:if>

			<c:forEach var="pageNum" begin="${startPage}" end="${endPage}">
				<c:choose>
					<c:when test="${pageNum == currentPage}">
						<button type="button" class="page-btn active" disabled>${pageNum}</button>
					</c:when>

					<c:otherwise>
						<button type="button" class="page-btn"
							onclick="loadNoticePage(${pageNum})">${pageNum}</button>
					</c:otherwise>
				</c:choose>
			</c:forEach>

			<c:if test="${currentPage < maxPage}">
				<button type="button" class="page-btn arrow"
					onclick="loadNoticePage(${currentPage + 1})">
					<span class="material-symbols-rounded">></span>
				</button>
			</c:if>

		</div>
	</c:if>
</div>