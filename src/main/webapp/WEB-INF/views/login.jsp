<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Login | TutorBook</title>
<link rel="icon" href="${ctx}/images/logo.svg" type="image/svg+xml">
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
<link href="${ctx}/css/style.css" rel="stylesheet">
</head>
<body class="auth-wrap">
<div id="loader" class="loader d-none"><div class="spinner-border text-primary"></div></div>
<div class="card auth-card p-4">
  <div class="text-center mb-3">
    <img src="${ctx}/images/logo.svg" width="48" height="48" alt="logo">
    <h4 class="fw-bold mt-2 mb-0 text-brand">TutorBook</h4>
    <small class="text-muted">Sign in to continue</small>
  </div>
  <ul class="nav nav-pills nav-fill mb-3">
    <li class="nav-item"><a class="nav-link ${role eq 'learner' ? 'active' : ''}" href="${ctx}/login?role=learner"><i class="bi bi-mortarboard me-1"></i>Learner</a></li>
    <li class="nav-item"><a class="nav-link ${role eq 'tutor' ? 'active' : ''}" href="${ctx}/login?role=tutor"><i class="bi bi-person-workspace me-1"></i>Tutor</a></li>
    <li class="nav-item"><a class="nav-link ${role eq 'admin' ? 'active' : ''}" href="${ctx}/login?role=admin"><i class="bi bi-shield-lock me-1"></i>Admin</a></li>
  </ul>
  <c:if test="${not empty sessionScope.flashMsg}">
    <div class="alert alert-${sessionScope.flashType}"><c:out value="${sessionScope.flashMsg}"/></div>
    <c:remove var="flashMsg" scope="session"/><c:remove var="flashType" scope="session"/>
  </c:if>
  <c:if test="${not empty error}"><div class="alert alert-danger"><i class="bi bi-exclamation-circle me-1"></i><c:out value="${error}"/></div></c:if>
  <form method="post" action="${ctx}/login" class="needs-validation" novalidate>
    <input type="hidden" name="role" value="${role}">
    <div class="mb-3">
      <label class="form-label">${role eq 'admin' ? 'Email or Username' : 'Email'}</label>
      <input type="${role eq 'admin' ? 'text' : 'email'}" name="email" class="form-control" required maxlength="100" value="<c:out value='${param.email}'/>">
      <div class="invalid-feedback">${role eq 'admin' ? 'Enter your email or username.' : 'Enter a valid email address.'}</div>
    </div>
    <div class="mb-3">
      <label class="form-label">Password</label>
      <input type="password" name="password" class="form-control" required>
      <div class="invalid-feedback">Password is required.</div>
    </div>
    <div class="d-grid"><button class="btn btn-primary" type="submit"><i class="bi bi-box-arrow-in-right me-1"></i>Login as ${role}</button></div>
  </form>
  <c:if test="${role ne 'admin'}">
    <p class="text-center mt-3 mb-0 small">New here? <a href="${ctx}/register?role=${role}">Create an account</a></p>
  </c:if>
  <p class="text-center mt-2 mb-0 small"><a href="${ctx}/">&larr; Back to home</a></p>
  <hr>
  <p class="small text-muted mb-0"><i class="bi bi-info-circle me-1"></i>Demo logins (from database.sql):
    admin@tutorbooking.com / admin123 &middot; anita.sharma@tutor.com / tutor123 &middot; aarav.kumar@learner.com / learner123</p>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${ctx}/js/app.js"></script>
</body>
</html>
