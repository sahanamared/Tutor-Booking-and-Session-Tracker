<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="card panel mb-3"><div class="card-body">
  <div class="d-flex gap-3 align-items-center mb-3">
    <div class="avatar">${fn:toUpperCase(fn:substring(learner.fullName, 0, 1))}</div>
    <div><h5 class="mb-0"><c:out value="${learner.fullName}"/></h5><div class="text-muted"><c:out value="${learner.educationLevel}"/></div></div>
  </div>
  <div class="row g-2 small">
    <div class="col-md-4"><i class="bi bi-envelope me-1 text-brand"></i><c:out value="${learner.email}"/></div>
    <div class="col-md-4"><i class="bi bi-telephone me-1 text-brand"></i><c:out value="${learner.phone}"/></div>
    <div class="col-md-4"><i class="bi bi-book me-1 text-brand"></i><c:out value="${empty learner.preferredSubject ? 'No preferred subject' : learner.preferredSubject}"/></div>
  </div>
</div></div>
<div class="card panel mb-3">
  <div class="card-header">Booking History</div>
  <c:set var="compact" value="true" scope="request"/>
  <%@ include file="/WEB-INF/views/common/sessions-table.jspf" %>
</div>
<a class="btn btn-primary" href="${ctx}/admin/learners/form?id=${learner.learnerId}"><i class="bi bi-pencil me-1"></i>Edit</a>
<a class="btn btn-outline-secondary" href="${ctx}/admin/learners">Back to list</a>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
