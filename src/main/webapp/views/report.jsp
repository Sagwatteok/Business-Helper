<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:if test="${requestScope.reportStartDate == null}">
    <jsp:forward page="/report" />
</c:if>

<fmt:setLocale value="ko_KR" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>BizMate | 분석 리포트</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/dashboard.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/report.css">
</head>
<body>
<div class="app-layout">
    <jsp:include page="/views/sidebar.jsp">
        <jsp:param name="activeMenu" value="report" />
    </jsp:include>

    <div class="page-area">
        <ui:header eyebrow="BizMate" title="분석 리포트" />

        <main class="main-content">
            <form method="get" action="${pageContext.request.contextPath}/report" class="report-filter">
                <label>
                    시작일
                    <input type="date" name="startDate" value="<c:out value="${requestScope.reportStartDate}" />" required>
                </label>
                <label>
                    종료일
                    <input type="date" name="endDate" value="<c:out value="${requestScope.reportEndDate}" />" required>
                </label>
                <button type="submit" class="primary-button">조회</button>
            </form>

            <c:choose>
                <c:when test="${not empty requestScope.reportError}">
                    <p class="report-error" role="alert"><c:out value="${requestScope.reportError}" /></p>
                </c:when>
                <c:otherwise>
                    <p class="report-period-note">직전 비교 기간 <c:out value="${requestScope.reportPreviousStart}" /> ~ <c:out value="${requestScope.reportPreviousEnd}" /></p>
                    <section class="metric-grid report-metrics" aria-label="기간 합계">
                        <article class="metric-card">
                            <p class="metric-label">총매출</p>
                            <strong class="metric-value">₩ <fmt:formatNumber value="${requestScope.reportSalesTotal}" pattern="#,##0" /></strong>
                            <p class="metric-description">직전 ₩ <fmt:formatNumber value="${requestScope.reportPreviousSales}" pattern="#,##0" /> / 차이 ₩ <c:if test="${requestScope.reportSalesChange gt 0}">+</c:if><fmt:formatNumber value="${requestScope.reportSalesChange}" pattern="#,##0" /></p>
                        </article>
                        <article class="metric-card">
                            <p class="metric-label">총지출</p>
                            <strong class="metric-value">₩ <fmt:formatNumber value="${requestScope.reportExpenseTotal}" pattern="#,##0" /></strong>
                            <p class="metric-description">직전 ₩ <fmt:formatNumber value="${requestScope.reportPreviousExpenses}" pattern="#,##0" /> / 차이 ₩ <c:if test="${requestScope.reportExpenseChange gt 0}">+</c:if><fmt:formatNumber value="${requestScope.reportExpenseChange}" pattern="#,##0" /></p>
                        </article>
                        <article class="metric-card">
                            <p class="metric-label">차액</p>
                            <strong class="metric-value">₩ <fmt:formatNumber value="${requestScope.reportBalance}" pattern="#,##0" /></strong>
                            <p class="metric-description">직전 ₩ <fmt:formatNumber value="${requestScope.reportPreviousBalance}" pattern="#,##0" /> / 차이 ₩ <c:if test="${requestScope.reportBalanceChange gt 0}">+</c:if><fmt:formatNumber value="${requestScope.reportBalanceChange}" pattern="#,##0" /></p>
                        </article>
                    </section>

                    <div class="report-breakdown">
                        <section class="top-product-card report-card">
                            <h2>메뉴별 수익성</h2>
                            <p class="report-section-note">현재 등록 원가 기준 추정치이며 예상 매출총이익이 높은 순으로 표시합니다.</p>
                            <c:choose>
                                <c:when test="${empty requestScope.reportProducts}">
                                    <p class="report-empty">선택한 기간에 매출 내역이 없습니다.</p>
                                </c:when>
                                <c:otherwise>
                                    <table class="top-product-table report-table">
                                        <thead>
                                            <tr>
                                                <th scope="col">상품명</th>
                                                <th scope="col" class="report-number">판매 수량</th>
                                                <th scope="col" class="report-number">매출액</th>
                                                <th scope="col" class="report-number">추정 원가 합계</th>
                                                <th scope="col" class="report-number">예상 매출총이익</th>
                                                <th scope="col" class="report-number">예상 마진율</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="product" items="${requestScope.reportProducts}">
                                                <tr>
                                                    <td><c:out value="${product.sales.productName}" /></td>
                                                    <td class="report-number"><fmt:formatNumber value="${product.sales.totalQuantity}" pattern="#,##0" /></td>
                                                    <td class="report-number">₩ <fmt:formatNumber value="${product.sales.totalAmount}" pattern="#,##0" /></td>
                                                    <c:choose>
                                                        <c:when test="${empty product.estimatedCost}">
                                                            <td colspan="3" class="report-muted">원가 확인 필요</td>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <td class="report-number">₩ <fmt:formatNumber value="${product.estimatedCost}" pattern="#,##0" /></td>
                                                            <td class="report-number">₩ <fmt:formatNumber value="${product.estimatedGrossProfit}" pattern="#,##0" /></td>
                                                            <td class="report-number"><fmt:formatNumber value="${product.estimatedMarginRate}" pattern="#,##0.0" />%</td>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </c:otherwise>
                            </c:choose>
                        </section>
                        <section class="top-product-card report-card">
                            <h2>분류별 지출 변화</h2>
                            <c:if test="${not empty requestScope.reportLargestExpenseIncrease}">
                                <p class="report-section-note">가장 많이 늘어난 지출은 <strong><c:out value="${requestScope.reportLargestExpenseIncrease.key}" /></strong>입니다. 직전 기간보다 <fmt:formatNumber value="${requestScope.reportLargestExpenseIncrease.value}" pattern="#,##0" />원 늘었습니다.</p>
                            </c:if>
                            <c:choose>
                                <c:when test="${empty requestScope.reportExpenseChanges}">
                                    <p class="report-empty">두 기간 모두 지출 내역이 없습니다.</p>
                                </c:when>
                                <c:otherwise>
                                    <table class="top-product-table report-table">
                                        <thead>
                                            <tr>
                                                <th scope="col">분류</th>
                                                <th scope="col" class="report-number">선택 기간</th>
                                                <th scope="col" class="report-number">직전 기간</th>
                                                <th scope="col" class="report-number">차이</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="category" items="${requestScope.reportExpenseChanges}">
                                                <tr>
                                                    <td><c:out value="${category.key}" /></td>
                                                    <td class="report-number">₩ <fmt:formatNumber value="${empty requestScope.reportExpenseCategories[category.key] ? 0 : requestScope.reportExpenseCategories[category.key]}" pattern="#,##0" /></td>
                                                    <td class="report-number">₩ <fmt:formatNumber value="${empty requestScope.reportPreviousExpenseCategories[category.key] ? 0 : requestScope.reportPreviousExpenseCategories[category.key]}" pattern="#,##0" /></td>
                                                    <td class="report-number">₩ <c:if test="${category.value gt 0}">+</c:if><fmt:formatNumber value="${category.value}" pattern="#,##0" /></td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </c:otherwise>
                            </c:choose>
                        </section>
                        <c:if test="${not empty requestScope.reportSalesActivity.channels}">
                            <section class="top-product-card report-card">
                                <h2>요일별 매출과 주문</h2>
                                <p class="report-section-note">하루 평균은 선택 기간에 포함된 해당 요일의 일수로 계산합니다. 매출이 없는 날도 포함됩니다.</p>
                                <table class="top-product-table report-table">
                                    <thead>
                                        <tr>
                                            <th scope="col">요일</th>
                                            <th scope="col" class="report-number">일수</th>
                                            <th scope="col" class="report-number">매출</th>
                                            <th scope="col" class="report-number">주문 수</th>
                                            <th scope="col" class="report-number">하루 평균 매출</th>
                                            <th scope="col" class="report-number">하루 평균 주문</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="day" items="${requestScope.reportSalesActivity.weekdays}">
                                            <tr>
                                                <td><c:out value="${day.label}" /></td>
                                                <td class="report-number"><fmt:formatNumber value="${day.days}" pattern="#,##0" />일</td>
                                                <td class="report-number">₩ <fmt:formatNumber value="${day.salesAmount}" pattern="#,##0" /></td>
                                                <td class="report-number"><fmt:formatNumber value="${day.orderCount}" pattern="#,##0" />건</td>
                                                <c:choose>
                                                    <c:when test="${day.days gt 0}">
                                                        <td class="report-number">₩ <fmt:formatNumber value="${day.averageSales}" pattern="#,##0" /></td>
                                                        <td class="report-number"><fmt:formatNumber value="${day.averageOrders}" pattern="#,##0.0" />건</td>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <td class="report-number">-</td>
                                                        <td class="report-number">-</td>
                                                    </c:otherwise>
                                                </c:choose>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </section>
                            <section class="top-product-card report-card">
                                <h2>시간대별 매출과 주문</h2>
                                <p class="report-section-note">매출은 각 품목의 판매 시각, 주문은 첫 품목의 판매 시각을 기준으로 시간대를 나눕니다.</p>
                                <table class="top-product-table report-table">
                                    <thead>
                                        <tr>
                                            <th scope="col">시간대 시작</th>
                                            <th scope="col" class="report-number">매출</th>
                                            <th scope="col" class="report-number">주문 수</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="hour" items="${requestScope.reportSalesActivity.hours}">
                                            <tr>
                                                <td><c:out value="${hour.label}" /></td>
                                                <td class="report-number">₩ <fmt:formatNumber value="${hour.salesAmount}" pattern="#,##0" /></td>
                                                <td class="report-number"><fmt:formatNumber value="${hour.orderCount}" pattern="#,##0" />건</td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </section>
                            <section class="top-product-card report-card">
                                <h2>주문 경로별 매출과 객단가</h2>
                                <p class="report-section-note">같은 날짜와 경로의 동일 주문번호는 한 건입니다. 번호 없는 행은 각각 한 건으로 세고, 객단가는 번호가 있는 주문만 사용합니다.</p>
                                <table class="top-product-table report-table">
                                    <thead>
                                        <tr>
                                            <th scope="col">주문 경로</th>
                                            <th scope="col" class="report-number">매출</th>
                                            <th scope="col" class="report-number">주문 수</th>
                                            <th scope="col" class="report-number">객단가</th>
                                            <th scope="col" class="report-number">주문번호 없는 매출</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="channel" items="${requestScope.reportSalesActivity.channels}">
                                            <tr>
                                                <td><c:out value="${empty channel.channel ? '경로 미입력' : channel.channel}" /></td>
                                                <td class="report-number">₩ <fmt:formatNumber value="${channel.salesAmount}" pattern="#,##0" /></td>
                                                <td class="report-number"><fmt:formatNumber value="${channel.orderCount}" pattern="#,##0" />건</td>
                                                <td class="report-number"><c:choose><c:when test="${empty channel.averageOrderAmount}">-</c:when><c:otherwise>₩ <fmt:formatNumber value="${channel.averageOrderAmount}" pattern="#,##0" /></c:otherwise></c:choose></td>
                                                <td class="report-number">₩ <fmt:formatNumber value="${channel.unnumberedSales}" pattern="#,##0" /></td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </section>
                        </c:if>
                    </div>
                </c:otherwise>
            </c:choose>
        </main>
    </div>
</div>
</body>
</html>
