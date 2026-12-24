<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page import="java.util.List,java.time.LocalDateTime,java.time.format.DateTimeFormatter"%>
<%@ page import="com.spot.SpotDTO"%>
<%@ page import="com.driver.DriverDTO"%>
<%  
List<SpotDTO> spotList = (List<SpotDTO>) request.getAttribute("spotList");
String selectedSpotCode = "";
if (spotList == null) { spotList = java.util.Collections.emptyList(); }
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>배송 상세 페이지</title>
<%@ include file="/../common/header.jsp"%>
<script
	src="https://ajax.googleapis.com/ajax/libs/jquery/3.7.1/jquery.js"></script>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/delivery/detail.css">
<%-- 추가 --%>

</head>
<body>

	<main class="wrap">

		<form action="/delivery_delete.delivery" method="post"
			id="deliveryForm">
			<table>
				<tr>
					<th>id</th>
					<th>배송상태</th>
					<th>송장번호</th>
					<th>보내는사람</th>
					<th>주문자연락처</th>
					<th>수취인명</th>
					<th>수취인연락처</th>
					<th>수취인주소</th>
					<th>담당자</th>
				</tr>

				<tr>
					<td><input type="number" name="did" value="${delivery.did}"
						readonly required></td>
					<td><input type="text" name="statuses"
						value="${delivery.statuses}" required></td>
					<td><input type="number" name="tr_num"
						value="${delivery.tr_num}" required></td>
					<td><input type="text" name="snd_nm"
						value="${delivery.snd_nm}" required></td>
					<td><input type="text" name="snd_tel"
						value="${delivery.snd_tel}" required></td>
					<td><input type="text" name="rcv_nm"
						value="${delivery.rcv_nm}" required></td>
					<td><input type="text" name="rcv_tel"
						value="${delivery.rcv_tel}" required></td>
					<td><input type="text" name="address"
						value="${delivery.address}" required></td>
					<td><input type="text" name="mgr" value="${delivery.mgr}"
						required></td>
				</tr>

			</table>
			<button id="upBtn" type="button">수정</button>
			<button type="submit">삭제</button>
		</form>

		<%-- 모바일 전용 --%>
		<form action="/delivery_delete.delivery" method="post"
			id="deliveryMForm">
			<table>
				<tr>
					<td>
						<div id="mBox">
							<div class="items">
								<span class="itemTitle">id</span> 
								<input type="number"
									class="mIn" name="did" value="${delivery.did}" readonly
									required>
							</div>
							<div class="items">
								<span class="itemTitle">배송상태</span> 
								<input type="text" class="mIn" name="statuses" value="${delivery.statuses}" required>
							</div>
							<div class="items">
								<span class="itemTitle">송장번호</span> <input type="number"
									class="mIn" name="tr_num" value="${delivery.tr_num}" required>
							</div>
							<div class="items">
								<span class="itemTitle">담당자</span> <input type="text"
									class="mIn" name="mgr" value="${delivery.mgr}" required>
							</div>
							<div class="items">
								<span class="itemTitle">보내는사람</span> <input type="text"
									class="mIn" name="snd_nm" value="${delivery.snd_nm}" required>
							</div>
							<div class="items">
								<span class="itemTitle">주문자연락처</span> <input type="text"
									class="mIn" name="snd_tel" value="${delivery.snd_tel}" required>
							</div>
							<div class="items">
								<span class="itemTitle">수취인명</span> <input type="text"
									class="mIn" name="rcv_nm" value="${delivery.rcv_nm}" required>
							</div>
							<div class="items">
								<span class="itemTitle">수취인연락처</span> <input type="text"
									class="mIn" name="rcv_tel" value="${delivery.rcv_tel}" required>
							</div>
							<div class="items">
								<span class="itemTitle">수취인주소</span> <input type="text"
									class="mIn" name="address" value="${delivery.address}" required>
							</div>
						</div>
					</td>
				</tr>
			</table>
			<button id="upMBtn" type="button">수정</button>
			<button type="submit">삭제</button>
		</form>


		<%-- 모바일 전용 --%>
		<form id="historyMForm">
			<table>

				<tbody id="historyMBody">
					<c:choose>
						<c:when test="${historyList.size() > 0}">
							<c:forEach var="history" items="${historyList}">
								<tr>
									<td>
										<div id="mBox">
											<div class="items">
												<span class="itemTitle">id</span><input type="number"
													class="mIn" name="id" value="${history.id}" readonly
													required>
											</div>
											<div class="items">
												<span class="itemTitle">배송ID</span><input type="number"
													class="mIn" name="did" value="${history.did}" required>
											</div>
											<div class="items">
												<span class="itemTitle">배송상태</span><input type="text"
													class="mIn" name="statuses" value="${history.statuses}"
													required>
											</div>
											<div class="items">
												<span class="itemTitle">일시</span><input
													type="datetime-local" class="mIn" name="dt"
													value="${history.dt}" required>
											</div>
											<div class="items">
												<span class="itemTitle">지점</span>
												<input type="hidden" class="mIn" name="branch" value="${history.branch}" required>
												<select name="spot_code" id="spot_code" required>
													<option value="">지점</option>
							  	                    <%
							  	                    if (!spotList.isEmpty()) {
							  	                        for (SpotDTO spot : spotList) {
							  	                            String spotCode = spot.getSpotCode();
							  	                            String spotName = spot.getSpotName();
							  	                            request.setAttribute("spnm", spotName);
							  	                    %>
							  	                    <option value="<%=spotCode%>" <c:if test="${spnm == history.branch}">selected</c:if>>
							  	                        <%=spotName%>
							  	                    </option>
							  	                    <%
							  	                        }
							  	                    }
							  	                    %>
												</select>
											</div>
											<div class="items">
												<span class="itemTitle">배송기사ID</span>
												<input type="text" class="mIn" name="login_id" value="${history.login_id}">
												<select class="form-control" id="login_id" name="login_id" style="display:none;" required>
													<option value="">기사선택</option>
												</select>
											</div>
											<div class="items">
												<span class="itemTitle">
													<button class="hUpMBtn" type="button" data-id="${history.id}">수정</button>
													<button class="hDelMBtn" type="submit" data-id="${history.id}">삭제</button>
												</span>
												<span></span>
											</div>
										</div>
									</td>
								</tr>
							</c:forEach>
						</c:when>
					</c:choose>
				</tbody>

			</table>
			<button id="rowMBtn" type="button">행 추가</button>
		</form>


		<form id="historyForm">
			<table>
				<thead>
					<tr>
						<th>id</th>
						<th>배송ID</th>
						<th>배송상태</th>
						<th>일시</th>
						<th>지점</th>
						<th>배송기사ID</th>
						<th>삭제</th>
					</tr>
				</thead>

				<tbody id="historyBody">
					<c:choose>
						<c:when test="${historyList.size() > 0}">
							<c:forEach var="history" items="${historyList}">
								<tr>
									<td>
										<input type="number" name="id" class="wIn" value="${history.id}" readonly required>
									</td>
									<td>
										<input type="number" name="did" class="wIn"  value="${history.did}" required>
									</td>
									<td>
										<input type="text" name="statuses" class="wIn"  value="${history.statuses}" required >
									</td>
									<td>
										<input type="datetime-local" class="wIn"  name="dt" value="${history.dt}" required>
									</td>
									<td>
										<input type="hidden" name="branch" class="wIn"  value="${history.branch}" required>
										<select name="spot_code" id="spot_code" required>
											<option value="">지점</option>
					  	                    <%
					  	                    if (!spotList.isEmpty()) {
					  	                        for (SpotDTO spot : spotList) {
					  	                            String spotCode = spot.getSpotCode();
					  	                            String spotName = spot.getSpotName();
					  	                            request.setAttribute("spnm", spotName);
					  	                    %>
					  	                    <option value="<%=spotCode%>" <c:if test="${spnm == history.branch}">selected</c:if>>
					  	                        <%=spotName%>
					  	                    </option>
					  	                    <%
					  	                        }
					  	                    }
					  	                    %>
										</select>
									</td>
									<td>
										<input type="text" name="login_id" class="wIn" value="${history.login_id}">
										<select class="form-control" id="login_id" name="login_id" style="display:none;" required>
											<option value="">기사선택</option>
										</select>
									</td>
									<td>
										<button class="hUpBtn" type="button" data-id="${history.id}">수정</button>
										<button class="hDelBtn" type="button" data-id="${history.id}">삭제</button>
									</td>
								</tr>
							</c:forEach>
						</c:when>
					</c:choose>
				</tbody>

			</table>
			<button id="rowBtn" type="button">행 추가</button>
			
		</form>
		<script>
		//지점별 배송기사 목록에 필요한 지점 코드 변수
		let spot_code = '';
		let statusArr = ['상품준비중', '배송준비중', '배송중', '배송완료'];
		
	/* 수정 */	
  	$("#upBtn, #upMBtn").click(function() { 
  	    const formData = $("#deliveryForm").serialize(); 

 	    $.ajax({
 	        url: "/delivery_update.delivery", 
 	        type: "POST",
 	       data: formData,
 	      success: function(result) {
 	    	    if(result === "success") {
 	    	        alert("배송정보가 수정되었습니다.");
 	    	    } else {
 	    	        alert("배송정보 수정에 실패했습니다.");
 	    	    }
 	    	}
  	    });

  	}); 
	
<% 
// 지점 일시의 max값 설정 위해 필요
LocalDateTime localDateTime = LocalDateTime.now();
// datetime-local 형식 (YYYY-MM-DDTHH:mm)
String formattedDateTime = localDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
request.setAttribute("currDate", formattedDateTime);
%>  
 	// 웹 전용 행추가
  	$("#rowBtn").click(function() {
  		spot_code = '';
  	    const newRow = `
  	        <tr>
  	            <td></td>
  	            <td><input type="number" name="did" value="${delivery.did}" required></td>
  	            <td><input type="text" name="statuses" required></td>
  	            <td><input type="datetime-local" name="dt" max="${currDate}" required></td>
  	            <td><select class="form-control" id="spot_code" name="spot_code" required>
  	                    <option value="">지점</option>

  	                    <%
  	                    if (!spotList.isEmpty()) {
  	                        for (SpotDTO spot : spotList) {
  	                            String spotCode = spot.getSpotCode();
  	                            String spotName = spot.getSpotName();
  	                    %>
  	                    <option value="<%=spotCode%>">
  	                        <%=spotName%>
  	                    </option>
  	                    <%
  	                        }
  	                    }
  	                    %>
  	                </select>
  	            </td>
  	            <td>
				<select class="form-control" id="login_id" name="login_id" required>
					<option value="">기사선택</option>
				</select>
  	            </td>
  	            <td>
  	                <button class="insBtn" type="button">저장</button>
  	                <button class="newDelBtn" type="button">삭제</button>
  	            </td>
  	        </tr>
  	    `;

  	    $("#historyBody").append(newRow);
  	});
	
	// 모바일 전용 행추가
	$("#rowMBtn").click(function() {
  		spot_code = '';
	    const newRow = `
	    	<tr>
			<td>
				<div id="mBox">
					<div class="items">
						<span class="itemTitle">id</span>
					</div>
					<div class="items">
						<span class="itemTitle">배송ID</span>
						<input type="number" class="mIn" name="did" value="${delivery.did}" required>
					</div>
					<div class="items">
						<span class="itemTitle">배송상태</span>
						<input type="text" class="mIn" name="statuses" required>
					</div>
					<div class="items">
						<span class="itemTitle">일시</span>
						<input type="datetime-local" class="mIn" max="${currDate}" name="dt" required>
					</div>
					<div class="items">
						<span class="itemTitle">지점</span>
			        	<select class="form-control" id="spot_code" name="spot_code" required>
								<option value="">지점</option>
								<%
								if (!spotList.isEmpty()) {
									for (SpotDTO spot : spotList) {
										String spotCode = spot.getSpotCode();
										String spotName = spot.getSpotName();
										boolean selected = spotCode != null && spotCode.equals(selectedSpotCode);
								%>
								<option value="<%=spotCode%>" <%=selected ? "selected" : ""%>>
									<%=spotName%>
								</option>

							<%}

							}%>
						</select>
					</div>
					<div class="items">
						<span class="itemTitle">배송기사ID</span>
						<select class="form-control" id="login_id" name="login_id" required>
							<option value="">기사선택</option>
						</select>
					</div>

					<div class="items">
						<span class="itemTitle">
							<button class="insBtn" type="button">저장</button>
							<button class="newDelBtn" type="">삭제</button>
						</span>
						<div class="itemContent"></div>
					</div>
				</div>
			</td>
		</tr>
	    `;
	
	    $("#historyMBody").append(newRow);
	});

	
	//지점별 배송기사 목록 가져오기
	$(document).on("change", "#spot_code", function(e){
		let webDiv = $(this).closest("#historyBody").length;
		let selectTag, txtTag;
		
		if(webDiv > 0){ // 웹화면일때
			selectTag = $(this).closest("tr").children().eq(5).children("select");
			txtTag = $(this).closest("tr").children().eq(5).children("input");
			spot_code = this.value;
		}else{ // 모바일 화면일때
			selectTag = $(this).closest("#mBox").children().eq(5).children("select");
			txtTag = $(this).closest("#mBox").children().eq(5).children("input");
			spot_code = this.value;
		}
		
		if(txtTag.length > 0){
			selectTag.show();
			txtTag.hide();
		}
		
		selectTag.empty();
		selectTag.append("<option value=''>기사선택</option>");
		
		if( Boolean(spot_code) ){
			// 비동기 방식으로 지점 가져오기
			$.ajax({
		        url: "/driver/spotDriverList.driver",
		        type: "POST",
		        data: {"spot_code" :  spot_code },
		        success: function(result) {
		        	let list = JSON.parse(result);
		        	
		            if(list.length > 0){
		            	list.forEach(function(obj){
		            		selectTag.append("<option value='"+obj[0]+"'>"+obj[1]+"("+obj[0]+")</option>" );
		            	});
		            }
		        },
		        error : function(err){
		        	console.log("에러 발생 : ", err);
		        }

		    });
			
		}else{
			alert("지점을 먼저 선택해 주세요.");
			return;
		}
		
	});
	
	
	//지점 선택 후 배송기사 선택할 수 있도록 처리
	$(document).on("click", "#login_id", function(e){
		if(spot_code == '') alert("지점을 먼저 선택해 주세요.");
	});
	
	// 배송 이력 행 저장
	$(document).on("click", ".insBtn", function() {
	    const row = $(this).closest("tr");
	
	    const formData = {
	        did: row.find("input[name='did']").val(),
	        statuses: row.find("input[name='statuses']").val(),
	        dt: row.find("input[name='dt']").val(),
	        login_id: row.find("select[name='login_id']").val(),
	        branch: row.find("select[name='spot_code'] option:selected").val()
	    };
	
	    $.ajax({
	        url: "/history_insert.delivery",
	        type: "POST",
	        data: formData,
	        success: function(result) {
	            if (result === "success") {
	                alert("배송이력이 등록되었습니다.");
	                location.reload();
	            } else {
	                alert("배송이력 등록에 실패했습니다.");
	            }
	        }
	    });
	
	});
	
	// 배송 이력 행 삭제
	$(document).on("click", ".newDelBtn", function() {
	    $(this).closest("tr").remove();
	});
	
	
	$(".hUpBtn, .hUpMBtn").click(function() {
		let lastAns = $(this).closest("form").attr("id");
		let selAns ;
		let selClassName, prevElement, prevElementStatus, nextElement, nextElementStatus;
		
		if(lastAns == 'historyForm'){//웹
			selClassName = ".wIn";
			selAns = this.parentElement.parentElement;
			prevElement = $(this).closest("tr").prev().children().eq(2).children();
			nextElement = $(this).closest("tr").next().children().eq(2).children();
		}else{ // 모바일
			selClassName = ".mIn";
			selAns = this.parentElement.parentElement.parentElement.parentElement.parentElement;
			prevElement = $(this).closest("tr").prev().children().children().children().eq(2).children().eq(1);
			nextElement = $(this).closest("tr").next().children().children().children().eq(2).children().eq(1);
		}
		
		if(prevElement.length <= 0)  prevElementStatus = '';
		else prevElementStatus = prevElement.val();
		
		if(nextElement.length <= 0)  nextElementStatus = '';
		else nextElementStatus = nextElement.val();
		
		let formElements = selAns.querySelectorAll(selClassName);
		console.log("formElements: ", formElements);
		let currentStatus = formElements[2].value;
		
		let prevStatusIdx = statusArr.indexOf(prevElementStatus);
		let currStatusIdx = statusArr.indexOf(currentStatus);
		let nextStatusIdx = statusArr.indexOf(nextElementStatus);
		
		if(currStatusIdx < 3){
			if(prevStatusIdx < 0){
				if(currStatusIdx > 0) {
					alert("맨 처음 이력은 상품준비중으로만 가능합니다.");
					formElements[2].value = "상품준비중";
					return;
				}
			}else{
				if(!(prevStatusIdx <= currStatusIdx && currStatusIdx >= nextStatusIdx)) {
					location.reload();
					alert("배송상태는 배송준비중, 배송중으로만 변경 가능합니다.");
					return;
				}
				if(prevStatusIdx > 0){
					if(currStatusIdx < 1) {
						alert("배송상태는 배송중, 배송완료만 변경가능합니다.");
						location.reload();
						return;
					}
				}else{ // 배송준비중인 경우
					if(currStatusIdx > 1){
						alert("배송상태는 배송준비중만 변경가능합니다.");
						formElements[2].value = "배송준비중";
						return;						
					}
				}
			}
		}else{ 
			if(prevStatusIdx < 0){
				alert("맨 처음 이력은 상품준비중으로만 가능합니다.");
				formElements[2].value = "상품준비중";
				return;
			}else{
				// 현재 수정할 이력 상태를 "배송완료"로 하는 경우, 이전 이력은 배송중(2)이상, 다음 이력은 없는 상태여야 함. 
				if( !(prevStatusIdx >= 2 && nextStatusIdx < 0) ){
					alert("배송완료로 변경하는 경우에는 반드시 배송중이상, 맨 마지막이력인 경우만 가능합니다.");
					location.reload();
					return;
				}
			}
			
		}
	    const formData = {
    		"id" : formElements[0].value,
    		"did" : formElements[1].value, 
    		"statuses" :  currentStatus,
    		"dt" :  formElements[3].value,
    		"spot_code" :  formElements[4].nextElementSibling.value,
    		"branch" :  formElements[4].nextElementSibling.options[formElements[4].nextElementSibling.options.selectedIndex].label,
    		"login_id" :  formElements[5].nextElementSibling.value
	    };
	    
	    console.log("formData: " , formData);
	    
	    $.ajax({
	        url: "/history_update.delivery",
	        type: "POST",
	        data: formData,

	        success:function(result){
	            if(result === "success"){
	                alert("배송이력이 수정되었습니다.");
	                location.reload();
	            } else {
	                alert("배송이력 수정에 실패했습니다.");
	            }
	        },
	        error:function(){
	            alert("서버 오류가 발생했습니다.");
	        }
	    });
	});
	
	//배송 이력 삭제하기
	$(document).on("click", ".hDelBtn, .hDelMBtn", function() {
		let lastAns = $(this).closest("form").attr("id"); // 웹, 모바일 구분하기 위한 변수
		// 이전 이력의 배송상태 가져오기
		let selClassName, prevElement, prevElementStatus;
		let historis, selTr = $(this).closest("tr").toArray()[0]; 
		
		// 웹/모바일 구분
		if(lastAns == 'historyForm'){//웹
			selClassName = ".wIn";
			historis = $(this).closest("#historyBody").children().toArray();
			prevElement = $(this).closest("tr").prev().children().eq(2).children();
		}else{ // 모바일
			selClassName = ".mIn";
			historis = $(this).closest("#historyMBody").children().toArray();
			prevElement = $(this).closest("tr").prev().children().children().children().eq(2).children().eq(1);
		}
		
		if(prevElement.length > 0){
			prevElementStatus = prevElement.val();
		}else{
			prevElementStatus = '상품준비중';
		}
		
		let currTagIdx = historis.indexOf(selTr);
		let lastYN = "no";
		
		if(currTagIdx == historis.length - 1) lastYN = "ok";
		
		console.log("historis: ", historis);
		console.log("selTr: ", selTr);
		console.log("lastYN: ", lastYN);
		console.log("prevElementStatus: ", prevElementStatus);
		
	    if (!confirm("이 배송이력을 삭제하시겠습니까?")) {
	        return;
	    }

	    const id = $(this).data("id");

	    $.ajax({
	        url: "/history_delete.delivery",
	        type: "POST",
	        data: {
	            id: id,
	            lastYN : lastYN,
	            lastStatus : prevElementStatus,
	            did : ${delivery.did}
	        },

	        success: function(result) {

	            if (result === "success") {
	                alert("배송이력이 삭제되었습니다.");
	                location.reload();

	            } else {
	                alert("배송이력 삭제에 실패했습니다.");
	            }
	        }, error: function() {
	            alert("서버 오류가 발생했습니다.");
	        }
	    });

	});
	
	$(function(){
		$("input[name=login_id]").show();
	});
	</script>
	</main>
</body>
</html>