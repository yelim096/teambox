<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8" isELIgnored="false"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1.0">
<title>공지사항</title>
<%@ include file="/common/driver_header.jsp"%>
<style>
html, body {
	width: 100%;
	min-height: 100%;
	margin: 0;
	padding: 0;
}
</style>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Rounded:opsz,wght,FILL,GRAD@20..48,400,0,0">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/driver/driver_notice.css">
</head>
<body>

	<main class="wrap">
		<div class="page-head">
			<h1>공지사항</h1>
			<p>teamBox의 새로운 소식과 안내사항을 확인하세요.</p>
		</div>

		<section class="card">
			<div class="card-head">
				<div class="card-title">
					<h2>공지사항 목록</h2>
					<p>
						총 <strong id="totalListCnt">${totalListCnt}</strong>개의 공지사항
					</p>
				</div>

				<form id="noticeSearchForm" class="notice-search"
					action="${pageContext.request.contextPath}/driver/notice_list"
					method="get">

					<div class="search-box">
						<span class="material-symbols-rounded">search</span> <input
							type="text" id="keyword" name="keyword"
							value="<c:out value='${keyword}'/>" placeholder="제목 또는 내용 검색">
					</div>

					<button type="submit" class="search-btn">검색</button>

				</form>
			</div>

			<div id="noticeListArea">
				<jsp:include page="/WEB-INF/driver/notice_list_ajax.jsp" />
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
			const keyword=keywordInput.value.trim();
			const params=new URLSearchParams();
		
			params.set("page",page);
			params.set("ajax","true");
		
			if(keyword!==""){
				params.set("keyword",keyword);
			}
		
			const url=contextPath+"/driver/notice_list?"+params.toString();
		
			console.log("DRIVER 공지 요청:",url);
		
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
				noticeListArea.innerHTML=html;
		
				const ajaxContent=noticeListArea.querySelector(".ajax-content");
		
				if(ajaxContent){
					totalListCnt.textContent=ajaxContent.dataset.totalCount;
				}
			})
			.catch(function(error){
				console.error("공지사항 조회 오류:",error);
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
			location.href=contextPath+"/driver/notice_detail?nid="+nid;
		}
		</script>
		<%@ include file="/common/footer.jsp"%>
</body>
</html>