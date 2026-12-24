<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>지점 목록</title>
<%@ include file="/../common/header.jsp" %>
<style>
html, body {
	width: 100%;
	min-height: 100%;
	margin: 0;
	padding: 0;
}
</style>
<link rel="stylesheet"
	href="https://fonts.googleapis.com/css2?family=Material+Symbols+Rounded:opsz,wght,FILL,GRAD@20..48,400,0,0">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/spot.css">
</head>
<body>
	<main class="wrap">
		<div class="page-head">
			<div class="page-title">
				<h1>지점 관리</h1>
				<p>등록된 지점 정보를 확인하고 관리합니다.</p>
			</div>

			<button type="button" class="btn btn-primary"
				onclick="location.href='${pageContext.request.contextPath}/spot/spot_create'">
				<span class="material-symbols-rounded">add</span> 지점 등록
			</button>
		</div>

		<section class="card">
			<div class="card-head">
				<div>
					<h2>지점 목록</h2>
					<p>
						조회된 지점 <strong id="totalListCnt">${totalListCnt}</strong>개
					</p>
				</div>

				<div class="card-actions">

					<%-- 상태 필터 --%>
					<div class="status-filter">
						<button type="button" id="filterAll"
							class="filter-btn ${empty status ? 'active' : ''}"
							onclick="changeSpotStatus('')">전체</button>

						<button type="button" id="filterUse"
							class="filter-btn ${status == 'Y' ? 'active' : ''}"
							onclick="changeSpotStatus('Y')">사용</button>

						<button type="button" id="filterStop"
							class="filter-btn ${status == 'N' ? 'active' : ''}"
							onclick="changeSpotStatus('N')">사용중지</button>
					</div>

					<%-- 검색 --%>
					<div class="card-tools">
						<form id="spotSearchForm" class="spot-search" method="get"
							action="${pageContext.request.contextPath}/spot/spot_list">

							<input type="hidden" id="status" name="status" value="${status}">

							<div class="search-box">
								<span class="material-symbols-rounded">search</span> <input
									type="text" id="keyword" name="keyword" value="${keyword}"
									placeholder="지점코드, 지점명, 지점장 검색">
							</div>

							<button type="submit" class="search-btn">검색</button>

						</form>
					</div>
				</div>
			</div>

			<%-- 비동기로 교체되는 영역 --%>
			<div id="spotListArea">
				<jsp:include page="/WEB-INF/spot/spot_list_ajax.jsp" />
			</div>
		</section>
	</main>

	<script>
		const contextPath="${pageContext.request.contextPath}";
		const spotListArea=document.getElementById("spotListArea");
		const searchForm=document.getElementById("spotSearchForm");
		const keywordInput=document.getElementById("keyword");
		const statusInput=document.getElementById("status");
		const totalListCnt=document.getElementById("totalListCnt");
		
		function loadSpotPage(page){
			const keyword=keywordInput.value.trim();
			const status=statusInput.value;
			const params=new URLSearchParams();
		
			params.set("page",page);
			params.set("ajax","true");
		
			if(status!==""){
				params.set("status",status);
			}
		
			if(keyword!==""){
				params.set("keyword",keyword);
			}
		
			const url=contextPath+"/spot/spot_list?"+params.toString();
		
			console.log("지점 요청 URL:",url);
		
			spotListArea.classList.add("loading");
		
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
				spotListArea.innerHTML=html;
		
				const ajaxContent=spotListArea.querySelector(".ajax-content");
		
				if(ajaxContent){
					totalListCnt.textContent=ajaxContent.dataset.totalCount;
				}
			})
			.catch(function(error){
				console.error("지점 비동기 조회 오류:",error);
				alert("지점 목록을 불러오지 못했습니다.");
			})
			.finally(function(){
				spotListArea.classList.remove("loading");
			});
		}
		
		// 상태 필터 변경
		function changeSpotStatus(status){
			statusInput.value=status;
		
			document.getElementById("filterAll")
				.classList.toggle("active",status==="");
		
			document.getElementById("filterUse")
				.classList.toggle("active",status==="Y");
		
			document.getElementById("filterStop")
				.classList.toggle("active",status==="N");
		
			loadSpotPage(1);
		}
		
		// 검색
		searchForm.addEventListener("submit",function(e){
			e.preventDefault();
			loadSpotPage(1);
		});
		
		// 상세페이지 이동
		function spotDetail(sid){
			location.href=contextPath+"/spot/spot_detail?sid="+sid;
		}
		</script>
		<%@ include file="/../common/footer.jsp"%>
</body>
</html>