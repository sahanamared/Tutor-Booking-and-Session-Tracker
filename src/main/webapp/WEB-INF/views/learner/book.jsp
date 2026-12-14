<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="row g-3">
  <div class="col-lg-7">
    <div class="card panel"><div class="card-header">Booking details with <c:out value="${tutor.fullName}"/></div><div class="card-body">
      <%@ include file="/WEB-INF/views/common/errors.jspf" %>
      <form method="post" action="${ctx}/learner/book" class="needs-validation" novalidate>
        <input type="hidden" name="tutorId" value="${tutor.tutorId}">
        <div class="mb-3"><label class="form-label">Subject *</label>
          <select name="subject" class="form-select" required>
            <option value="">Select subject...</option>
            <c:forEach var="sub" items="${fn:split(tutor.specialization, ',')}">
              <c:set var="subj" value="${fn:trim(sub)}"/>
              <option value="<c:out value='${subj}'/>" ${param.subject eq subj ? 'selected' : ''}><c:out value="${subj}"/></option>
            </c:forEach>
          </select><div class="invalid-feedback">Please select a subject.</div></div>
        <div class="row g-3">
          <div class="col-md-4"><label class="form-label">Date *</label>
            <input type="date" name="sessionDate" class="form-control" required min="${today}" value="<c:out value='${param.sessionDate}'/>">
            <div class="invalid-feedback">Select a date today or later.</div></div>
          <div class="col-md-4"><label class="form-label">Start time *</label>
            <input type="time" name="startTime" class="form-control" required value="<c:out value='${param.startTime}'/>">
            <div class="invalid-feedback">Select a start time.</div></div>
          <div class="col-md-4"><label class="form-label">Duration *</label>
            <select name="duration" id="duration" class="form-select" required>
              <c:forEach items="${durations}" var="d"><option value="${d}" ${(empty param.duration ? 60 : param.duration) eq d ? 'selected' : ''}>${d} minutes</option></c:forEach>
            </select></div>
        </div>
        <div class="mb-3 mt-3"><label class="form-label">Notes for the tutor</label>
          <textarea name="remarks" class="form-control" rows="2" maxlength="500" placeholder="Topics you want to cover (optional)"><c:out value="${param.remarks}"/></textarea></div>
        <div class="alert alert-primary d-flex justify-content-between align-items-center">
          <span>Hourly rate: <strong id="hourlyRate" data-rate="${tutor.hourlyRate}">&#8377;<fmt:formatNumber value="${tutor.hourlyRate}" maxFractionDigits="2"/></strong></span>
          <span>Estimated total: <strong id="amountPreview" class="fs-5">-</strong></span>
        </div>
        <c:choose>
          <c:when test="${empty slots}"><div class="alert alert-warning mb-0">This tutor has not published available slots yet, so booking is unavailable.</div></c:when>
          <c:otherwise>
            <button class="btn btn-primary" type="submit"><i class="bi bi-calendar-check me-1"></i>Submit Booking</button>
            <a class="btn btn-outline-secondary" href="${ctx}/learner/tutors">Cancel</a>
          </c:otherwise>
        </c:choose>
      </form>
    </div></div>
  </div>
  <div class="col-lg-5">
    <div class="card panel"><div class="card-header"><span><i class="bi bi-clock me-1"></i>Tutor's weekly availability</span></div>
      <c:choose>
        <c:when test="${empty slots}"><div class="empty-state"><i class="bi bi-clock-history"></i>No slots published.</div></c:when>
        <c:otherwise><ul class="list-group list-group-flush">
          <c:forEach items="${slots}" var="a"><li class="list-group-item d-flex justify-content-between"><span>${a.dayOfWeek}</span><span class="text-muted">${a.startTime} - ${a.endTime}</span></li></c:forEach>
        </ul>
        <div class="card-footer small text-muted">Your session must fit fully inside one of these slots and must not overlap another booking.</div></c:otherwise>
      </c:choose>
    </div>
  </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
