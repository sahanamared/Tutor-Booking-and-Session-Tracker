<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="pwRequired" value="true" scope="request"/>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Register | TutorBook</title>
<link rel="icon" href="${ctx}/images/logo.svg" type="image/svg+xml">
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
<link href="${ctx}/css/style.css" rel="stylesheet">
</head>
<body class="auth-wrap">
<div id="loader" class="loader d-none"><div class="spinner-border text-primary"></div></div>
<div class="card auth-card p-4" style="max-width:760px">
  <div class="text-center mb-3">
    <img src="${ctx}/images/logo.svg" width="48" height="48" alt="logo">
    <h4 class="fw-bold mt-2 mb-0 text-brand">Create your account</h4>
  </div>
  <ul class="nav nav-pills nav-fill mb-3">
    <li class="nav-item"><a class="nav-link ${role eq 'learner' ? 'active' : ''}" href="${ctx}/register?role=learner"><i class="bi bi-mortarboard me-1"></i>I'm a Learner</a></li>
    <li class="nav-item"><a class="nav-link ${role eq 'tutor' ? 'active' : ''}" href="${ctx}/register?role=tutor"><i class="bi bi-person-workspace me-1"></i>I'm a Tutor</a></li>
  </ul>
  <%@ include file="/WEB-INF/views/common/errors.jspf" %>
  <form method="post" action="${ctx}/register" class="needs-validation" novalidate>
    <input type="hidden" name="role" value="${role}">
    <c:choose>
      <c:when test="${role eq 'tutor'}"><%@ include file="/WEB-INF/views/common/tutor-fields.jspf" %></c:when>
      <c:otherwise><%@ include file="/WEB-INF/views/common/learner-fields.jspf" %></c:otherwise>
    </c:choose>
    <div class="d-grid mt-4"><button class="btn btn-primary" type="submit"><i class="bi bi-person-plus me-1"></i>Register</button></div>
  </form>
  <p class="text-center mt-3 mb-0 small">Already registered? <a href="${ctx}/login?role=${role}">Login</a></p>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${ctx}/js/app.js"></script>
</body>
</html>
