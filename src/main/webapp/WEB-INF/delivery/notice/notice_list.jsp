<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>공지사항 목록</title>
<%@ include file="/../common/header.jsp" %>
<style>
@import
	url("https://cdn.jsdelivr.net/gh/sunn-us/SUIT/fonts/static/woff2/SUIT.css")
	;
html, body {
	width: 100%;
	min-height: 100%;
	margin: 0;
	padding: 0;
}
</style>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/notice.css">
</head>
<body>
	<main class="wrap">
		<div class="page-head">
			<div class="page-title">
				<h1>공지사항</h1>
				<p>등록된 공지사항을 확인하고 관리합니다.</p>
			</div>

			<button type="button" class="btn btn-primary"
				onclick="location.href='${pageContext.request.contextPath}/notice/notice_create'">
				<span class="material-symbols-rounded"></span> 공지사항 등록
			</button>
		</div>

		<section class="card">
			<div class="card-head">
				<div>
					<h2>공지사항 목록</h2>
					<p>
						조회된 공지사항 <strong id="totalListCnt">${totalListCnt}</strong>건
					</p>
				</div>

				<div class="card-tools">
					<form id="noticeSearchForm" class="notice-search" method="get"
						action="${pageContext.request.contextPath}/notice/notice_list">

						<div class="search-box">
							<span class="material-symbols-rounded"></span> <input
								type="text" id="keyword" name="keyword" value="${keyword}"
								placeholder="제목, 내용, 작성자 검색">
						</div>

						<button type="submit" class="search-btn">검색</button>
					</form>
				</div>
			</div>

			<!-- 비동기로 교체되는 영역 -->
			<div id="noticeListArea">
				<jsp:include page="/WEB-INF/delivery/notice/notice_list_ajax.jsp" />
			</div>
		</section>
	</main>

	<script>
			const contextPath="${pageContext.request.contextPath}";
			const noticeListArea=document.getElementById("noticeListArea");
			const searchForm=document.getElementById("noticeSearchForm");
			const keywordInput=document.getElementById("keyword");
			const totalListCnt=document.getElementById("totalListCnt");
			
			function loadNoticePage(page){
				console.log("클릭한 페이지:",page);
			
				const keyword=keywordInput.value.trim();
				const params=new URLSearchParams();
			
				params.set("page",page);
				params.set("ajax","true");
			
				if(keyword!==""){
					params.set("keyword",keyword);
				}
			
				const url=contextPath+"/notice/notice_list?"+params.toString();
			
				console.log("요청 URL:",url);
			
				noticeListArea.classList.add("loading");
			
				fetch(url,{
					method:"GET",
					cache:"no-store"
				})
				.then(function(response){
					console.log("응답 상태:",response.status);
			
					if(!response.ok){
						throw new Error("HTTP 오류 : "+response.status);
					}
			
					return response.text();
				})
				.then(function(html){
					console.log("비동기 요청 성공");
			
					noticeListArea.innerHTML=html;
			
					const ajaxContent=noticeListArea.querySelector(".ajax-content");
			
					if(ajaxContent){
						totalListCnt.textContent=ajaxContent.dataset.totalCount;
					}
				})
				.catch(function(error){
					console.error("공지사항 비동기 조회 오류:",error);
					alert("공지사항을 불러오지 못했습니다.");
				})
				.finally(function(){
					noticeListArea.classList.remove("loading");
				});
			}
			
			searchForm.addEventListener("submit",function(e){
				e.preventDefault();
				loadNoticePage(1);
			});
			
			function noticeDetail(nid){
				location.href=contextPath+"/notice/notice_detail?nid="+nid;
			}
</script>
<%@ include file="/../common/footer.jsp" %>
</body>