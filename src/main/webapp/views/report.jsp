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
                    <section class="metric-grid report-metrics" aria-label="기간 합계">
                        <article class="metric-card">
                            <p class="metric-label">총매출</p>
                            <strong class="metric-value">₩ <fmt:formatNumber value="${requestScope.reportSalesTotal}" pattern="#,##0" /></strong>
                        </article>
                        <article class="metric-card">
                            <p class="metric-label">총지출</p>
                            <strong class="metric-value">₩ <fmt:formatNumber value="${requestScope.reportExpenseTotal}" pattern="#,##0" /></strong>
                        </article>
                        <article class="metric-card">
                            <p class="metric-label">차액</p>
                            <strong class="metric-value">₩ <fmt:formatNumber value="${requestScope.reportBalance}" pattern="#,##0" /></strong>
                        </article>
                    </section>

                    <div class="report-breakdown">
                        <section class="top-product-card report-card">
                            <h2>상품별 판매</h2>
                            <c:choose>
                                <c:when test="${empty requestScope.reportProducts}">
                                    <p class="report-empty">선택한 기간에 매출 내역이 없습니다.</p>
                                </c:when>
                                <c:otherwise>
                                    <table class="top-product-table report-table">
                                        <thead>
                                            <tr><th scope="col">상품명</th><th scope="col" class="report-number">판매 수량</th><th scope="col" class="report-number">매출액</th></tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="product" items="${requestScope.reportProducts}">
                                                <tr>
                                                    <td><c:out value="${product.productName}" /></td>
                                                    <td class="report-number"><fmt:formatNumber value="${product.totalQuantity}" pattern="#,##0" /></td>
                                                    <td class="report-number">₩ <fmt:formatNumber value="${product.totalAmount}" pattern="#,##0" /></td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </c:otherwise>
                            </c:choose>
                        </section>
                        <section class="top-product-card report-card">
                            <h2>분류별 지출</h2>
                            <c:choose>
                                <c:when test="${empty requestScope.reportExpenseCategories}">
                                    <p class="report-empty">선택한 기간에 지출 내역이 없습니다.</p>
                                </c:when>
                                <c:otherwise>
                                    <table class="top-product-table report-table">
                                        <thead>
                                            <tr><th scope="col">분류</th><th scope="col" class="report-number">지출액</th></tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="category" items="${requestScope.reportExpenseCategories}">
                                                <tr>
                                                    <td><c:out value="${category.key}" /></td>
                                                    <td class="report-number">₩ <fmt:formatNumber value="${category.value}" pattern="#,##0" /></td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </c:otherwise>
                            </c:choose>
                        </section>
                    </div>
                </c:otherwise>
            </c:choose>
        </main>
    </div>
</div>
</body>
</html>
