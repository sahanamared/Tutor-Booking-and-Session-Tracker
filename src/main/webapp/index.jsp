<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>TutorBook - Tutor Booking and Session Tracker</title>
<link rel="icon" href="${ctx}/images/logo.svg" type="image/svg+xml">
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
<link href="${ctx}/css/style.css" rel="stylesheet">
</head>
<body>
<section class="hero text-center">
  <div class="container">
    <img src="${ctx}/images/logo.svg" width="64" height="64" alt="logo" class="mb-3">
    <h1 class="fw-bold display-5">Tutor Booking &amp; Session Tracker</h1>
    <p class="lead mb-4">Find the right tutor, book sessions in seconds and track your learning journey.</p>
    <c:if test="${not empty sessionScope.role}">
      <a class="btn btn-light btn-lg" href="${ctx}/${sessionScope.role}/dashboard"><i class="bi bi-speedometer2 me-1"></i>Go to my dashboard</a>
    </c:if>
  </div>
</section>
<div class="container pb-5">
  <div class="row g-4 justify-content-center">
    <div class="col-md-4"><div class="card role-card text-center p-4 h-100">
      <div class="icon"><i class="bi bi-mortarboard"></i></div><h5>Learner</h5>
      <p class="text-muted small">Browse tutors, book sessions and view your booking history.</p>
      <div class="d-grid gap-2"><a class="btn btn-primary" href="${ctx}/login?role=learner">Learner Login</a>
      <a class="btn btn-outline-primary" href="${ctx}/register?role=learner">Register</a></div></div></div>
    <div class="col-md-4"><div class="card role-card text-center p-4 h-100">
      <div class="icon"><i class="bi bi-person-workspace"></i></div><h5>Tutor</h5>
      <p class="text-muted small">Manage your profile, availability and booking requests.</p>
      <div class="d-grid gap-2"><a class="btn btn-primary" href="${ctx}/login?role=tutor">Tutor Login</a>
      <a class="btn btn-outline-primary" href="${ctx}/register?role=tutor">Register as Tutor</a></div></div></div>
    <div class="col-md-4"><div class="card role-card text-center p-4 h-100">
      <div class="icon"><i class="bi bi-shield-lock"></i></div><h5>Administrator</h5>
      <p class="text-muted small">Manage tutors, learners and monitor every session.</p>
      <div class="d-grid gap-2"><a class="btn btn-primary" href="${ctx}/login?role=admin">Admin Login</a></div></div></div>
  </div>
</div>
</body>
</html>
