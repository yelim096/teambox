<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>배송 목록</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/driver/list.css">
</head>
<body>
	<%@ include file="/common/driver_header.jsp"%>

    <h2>배송 목록 (오늘 할일)</h2>
    <div class="info">
        배송 기사: ${loginDriver.driverName} (${loginDriver.driverCode})
    </div>

    <!-- 상태별 탭 메뉴 -->
    <div class="tabs">
        <a href="/DeliveryOneDriverList.driver?status=ALL" class="${param.status == null || param.status == 'ALL' ? 'active' : ''}">전체 (${totalCount})</a>
        <a href="/DeliveryOneDriverList.driver?status=배송준비중" class="${param.status == '배송준비중' ? 'active' : ''}">배송준비중 (${readyCount})</a>
        <a href="/DeliveryOneDriverList.driver?status=배송중" class="${param.status == '배송중' ? 'active' : ''}">배송중 (${ingCount})</a>
        <a href="/DeliveryOneDriverList.driver?status=배송완료" class="${param.status == '배송완료' ? 'active' : ''}">배송완료 (${doneCount})</a>
    </div>
    
    <!-- [PC 화면용] 테이블 형태 -->
    <div class="pc-table-container">
        <table>
            <thead>
                <tr>
                    <th>운송장 번호</th>
                    <th>수령인 및 주소</th>
                    <th>상태</th>
                    <th>상태 변경</th>
                    <th>작업</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty deliveryList}">
                        <tr>
                            <td colspan="5" class="empty-row">배송 목록이 없습니다.</td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="delivery" items="${deliveryList}">
                            <tr>
                                <td><strong>${delivery.get(0).tr_num}</strong></td>
                                <td style="text-align: left;">
                                    <strong>수령인:</strong> ${delivery.get(0).rcv_nm} (${delivery.get(0).rcv_tel})<br>
                                    <span style="font-size: 12px; color: #666;">주소: ${delivery.get(0).address}</span>
                                </td>
                                <td>
                                	<span class="status-badge
                                	      ${delivery.get(0).statuses == '배송준비중' ? 'status-ready' :
                                		  delivery.get(0).statuses == '배송중' ? 'status-ing' :
                                		  delivery.get(0).statuses == '배송완료' ? 'status-done' : ''}">
                                		  ${delivery.get(0).statuses}
                                	</span>
                                </td>
                                <td>
                                    <form action="/DeliveryOneDriverUpdateStatus.driver" style="display:inline; margin: 0;">
                                        <input type="hidden" name="trackingNo" value="${delivery.get(0).tr_num}">
                                        <input type="hidden" name="old_status" value="${delivery.get(0).statuses }">
                                        <c:choose>
                                        	<c:when test="${delivery.get(3).id >= delivery.get(3).maxId}">
                                        		<c:choose>
                                        			<c:when test="${delivery.get(3).cnt > 1}">
	                                        			<select name="status" onchange="chkStatus(this, '${delivery.get(0).statuses}')" style="padding: 4px; font-size: 12px;">
				                                            <option value="배송준비중" ${delivery.get(0).statuses == '배송준비중' ? 'selected' : ''}>배송준비중</option>
				                                            <option value="배송중" ${delivery.get(0).statuses == '배송중' ? 'selected' : ''}>배송중</option>
				                                            <option value="배송완료" ${delivery.get(0).statuses == '배송완료' ? 'selected' : ''}>배송완료</option>
				                                        </select>
                                        			</c:when>
                                        			<c:otherwise>
                                        				<select name="status" onchange="chkStatus(this, '${delivery.get(0).statuses}')" style="padding: 4px; font-size: 12px;">
				                                            <option value="상품준비중">상품준비중</option>
				                                        </select>
                                        			</c:otherwise>
                                        		</c:choose>
                                        	</c:when>
                                        	<c:otherwise><span style="font-size: 13px;">상태변경 불가</span></c:otherwise>
                                        </c:choose>
                                        
                                    </form>
                                </td>
                                <td>
                                    <a href="/DeliveryOneDriverDetail.driver?trackingNo=${delivery.get(0).tr_num}" class="btn-detail">상세보기</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>

    <!-- [모바일 화면용] 위아래로 스크롤되는 카드 형태 -->
    <div class="mobile-card-container">
        <c:choose>
            <c:when test="${empty deliveryList}">
                <div class="empty-card">배송 목록이 없습니다.</div>
            </c:when>
            <c:otherwise>
                <c:forEach var="delivery" items="${deliveryList}">
                    <div class="delivery-card">
                        <div class="card-header">
                            <strong>운송장: ${delivery.get(0).tr_num}</strong>
                            <span style="color: #0d6efd; font-weight: bold;">${delivery.get(0).statuses}</span>
                        </div>
                        <div class="card-body">
                            <div><strong>수령인:</strong> ${delivery.get(0).rcv_nm} (${delivery.get(0).rcv_tel})</div>
                            <div style="color: #666; margin-top: 4px; font-size: 12px;"><strong>주소:</strong> ${delivery.get(0).address}</div>
                        </div>
                        <div class="card-footer">
                            <form action="/DeliveryOneDriverUpdateStatus.driver" method="post" style="margin: 0;">
                                <input type="hidden" name="trackingNo" value="${delivery.get(0).tr_num}">
                                <input type="hidden" name="old_status" value="${delivery.get(0).statuses }">
                                <c:choose>
                                	<c:when test="${delivery.get(3).id >= delivery.get(3).maxId}">
                                		<c:choose>
                                			<c:when test="${delivery.get(3).cnt > 1}">
                                 			<select name="status" onchange="chkStatus(this, '${delivery.get(0).statuses}')" style="padding: 4px; font-size: 12px;">
		                                        <option value="배송준비중" ${delivery.get(0).statuses == '배송준비중' ? 'selected' : ''}>배송준비중</option>
		                                        <option value="배송중" ${delivery.get(0).statuses == '배송중' ? 'selected' : ''}>배송중</option>
		                                        <option value="배송완료" ${delivery.get(0).statuses == '배송완료' ? 'selected' : ''}>배송완료</option>
		                                    </select>
                                			</c:when>
                                			<c:otherwise>
                                				<select name="status" onchange="chkStatus(this, '${delivery.get(0).statuses}')" style="padding: 5px; font-size: 12px; border-radius: 4px; border: 1px solid #ced4da;">
			                                        <option value="상품준비중">상품준비중</option>
			                                    </select>
			                                </c:otherwise>
                                		</c:choose>
                                	</c:when>
                                	<c:otherwise><span style="font-size: 13px;">상태변경 불가</span></c:otherwise>
                                </c:choose>                      
                            </form>
                            <a href="/DeliveryOneDriverDetail.driver?trackingNo=${delivery.get(0).tr_num}" class="btn-detail">상세보기</a>
                        </div>
                    </div>
                </c:forEach>	
            </c:otherwise>
        </c:choose>
    </div>
    <script>
    function chkStatus(selectTag, currStatus){
    	let stateArr = ["배송준비중", "배송중", "배송완료"];
    	let selval = selectTag.value;
    	let selStatusIdx = stateArr.indexOf(selval);
    	let currStatusIdx = stateArr.indexOf(currStatus);
    	
    	console.log("selectTag", selectTag);
    	
    	if(selStatusIdx < currStatusIdx) {
    		let msg = "";
    		console.log("stateArr: ", stateArr);
    		
    		for(let i = currStatusIdx; i < stateArr.length;  i++){
    			if(i == stateArr.length -1)  msg += stateArr[i];
    			else msg += stateArr[i] + ", ";
    		}
    		alert("배송상태는 ("+msg+") 중에서만 변경가능합니다.");
    		selectTag.options[currStatusIdx].selected = "selected";
    		return;
    	}else{
    		selectTag.form.submit();
    	}
    }
    </script>

    <!-- 페이징 영역 -->
    <div class="pagination">
        <c:forEach begin="1" end="${maxPage}" var="i">
            <c:choose>
                <c:when test="${page == i}">
                    <span style="color: #000; text-decoration: underline;">${i}</span>
                </c:when>
                <c:otherwise>
                    <a href="driverList.driver?status=${param.status}&page=${i}">${i}</a>
                </c:otherwise>
            </c:choose>
        </c:forEach>
    </div>
	<%@ include file="/common/footer.jsp"%>
</body>
</html>