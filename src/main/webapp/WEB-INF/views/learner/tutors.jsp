<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="card panel mb-3"><div class="card-body">
  <form method="get" action="${ctx}/learner/tutors" class="row g-2">
    <div class="col-md-3"><input type="text" name="q" class="form-control" placeholder="Search tutor name" value="<c:out value='${param.q}'/>"></div>
    <div class="col-md-3">
      <select name="subject" class="form-select"><option value="">All subjects</option>
        <c:forEach items="${subjects}" var="sub"><option value="${sub}" ${param.subject eq sub ? 'selected' : ''}><c:out value="${sub}"/></option></c:forEach>
      </select>
    </div>
    <div class="col-md-2"><input type="number" name="minExp" min="0" class="form-control" placeholder="Min experience (yrs)" value="<c:out value='${param.minExp}'/>"></div>
    <div class="col-md-2"><input type="number" name="maxRate" min="0" step="0.01" class="form-control" placeholder="Max rate (&#8377;/hr)" value="<c:out value='${param.maxRate}'/>"></div>
    <div class="col-md-2 d-flex gap-2">
      <button class="btn btn-primary flex-fill"><i class="bi bi-search"></i></button>
      <a class="btn btn-outline-secondary" href="${ctx}/learner/tutors" title="Clear search"><i class="bi bi-x-lg"></i></a>
    </div>
  </form>
</div></div>
<c:choose>
  <c:when test="${empty tutors}"><div class="card panel"><div class="empty-state"><i class="bi bi-person-x"></i>No tutors match your search.</div></div></c:when>
  <c:otherwise>
    <div class="row g-3">
      <c:forEach items="${tutors}" var="t">
        <div class="col-md-6 col-xl-4">
          <div class="card tutor-card"><div class="card-body d-flex flex-column">
            <div class="d-flex gap-3 align-items-center mb-2">
              <div class="avatar">${fn:toUpperCase(fn:substring(t.fullName, 0, 1))}</div>
              <div><h6 class="mb-0"><c:out value="${t.fullName}"/></h6><div class="small text-muted"><c:out value="${t.qualification}"/></div></div>
            </div>
            <div class="mb-2"><c:forEach var="sub" items="${fn:split(t.specialization, ',')}"><span class="badge bg-primary-subtle text-primary-emphasis me-1"><c:out value="${fn:trim(sub)}"/></span></c:forEach></div>
            <div class="small text-muted mb-3"><i class="bi bi-award me-1"></i>${t.experienceYears} yrs experience
              <span class="ms-3 fw-bold text-brand">&#8377;<fmt:formatNumber value="${t.hourlyRate}" maxFractionDigits="2"/>/hr</span></div>
            <div class="mt-auto d-flex gap-2">
              <a class="btn btn-outline-primary btn-sm flex-fill" href="${ctx}/learner/tutors/view?id=${t.tutorId}">View Profile</a>
              <a class="btn btn-primary btn-sm flex-fill" href="${ctx}/learner/book?tutorId=${t.tutorId}">Book</a>
            </div>
          </div></div>
        </div>
      </c:forEach>
    </div>
  </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
