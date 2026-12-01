<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:if test="${requestScope.storeSettings == null}">
    <jsp:forward page="/settings/store" />
</c:if>

<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>BizMate | 가게 정보</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/dashboard.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/store_settings.css">
</head>
<body>
<div class="app-layout">
    <jsp:include page="/views/sidebar.jsp">
        <jsp:param name="activeMenu" value="settings" />
    </jsp:include>

    <div class="page-area">
        <ui:header eyebrow="설정" title="가게 정보" />
        <main class="main-content">
            <form method="post" action="${pageContext.request.contextPath}/settings/store" class="metric-card store-form">
                <c:if test="${requestScope.storeSaved}">
                    <p class="store-success" role="status">가게 정보를 저장했습니다.</p>
                </c:if>
                <c:if test="${not empty requestScope.storeError}">
                    <p class="store-error" role="alert"><c:out value="${requestScope.storeError}" /></p>
                </c:if>

                <label>
                    가게 이름
                    <input type="text" name="storeName" maxlength="80" value="<c:out value="${requestScope.storeSettings.name}" />" required>
                </label>
                <label>
                    업종 (선택)
                    <input type="text" name="businessType" maxlength="60" value="<c:out value="${requestScope.storeSettings.businessType}" />">
                </label>
                <button type="submit" class="primary-button">저장</button>
            </form>
        </main>
    </div>
</div>
</body>
</html>
