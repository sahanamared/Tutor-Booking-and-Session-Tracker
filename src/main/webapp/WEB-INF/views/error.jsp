<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Error | TutorBook</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
<link href="${ctx}/css/style.css" rel="stylesheet">
</head>
<body class="auth-wrap">
<div class="card auth-card p-4 text-center">
  <div class="display-4 text-danger"><i class="bi bi-exclamation-triangle"></i></div>
  <h4 class="mt-2">Oops, something went wrong</h4>
  <p class="text-muted">
    <c:choose>
      <c:when test="${not empty errorMessage}"><c:out value="${errorMessage}"/></c:when>
      <c:otherwise>The page you requested could not be displayed.</c:otherwise>
    </c:choose>
  </p>
  <div><a href="${ctx}/" class="btn btn-primary"><i class="bi bi-house me-1"></i>Back to Home</a></div>
</div>
</body>
</html>
