<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="row g-3 mb-4">
  <div class="col-sm-6 col-xl-3"><div class="stat-card"><div class="stat-icon bg-blue"><i class="bi bi-journal-text"></i></div>
    <div><div class="stat-value">${totalBookings}</div><div class="stat-label">Total Bookings</div></div></div></div>
  <div class="col-sm-6 col-xl-3"><div class="stat-card"><div class="stat-icon bg-amber"><i class="bi bi-inbox"></i></div>
    <div><div class="stat-value">${counts['Pending']}</div><div class="stat-label">Pending Requests</div></div></div></div>
  <div class="col-sm-6 col-xl-3"><div class="stat-card"><div class="stat-icon bg-sky"><i class="bi bi-calendar-event"></i></div>
    <div><div class="stat-value">${upcoming}</div><div class="stat-label">Upcoming Sessions</div></div></div></div>
  <div class="col-sm-6 col-xl-3"><div class="stat-card"><div class="stat-icon bg-green"><i class="bi bi-check2-circle"></i></div>
    <div><div class="stat-value">${counts['Completed']}</div><div class="stat-label">Completed Sessions</div></div></div></div>
</div>
<div class="row g-3">
  <div class="col-lg-8">
    <div class="card panel">
      <div class="card-header"><span>Recent Booking Activity</span><a class="btn btn-sm btn-outline-primary" href="${ctx}/tutor/sessions">View all</a></div>
      <c:set var="compact" value="true" scope="request"/>
      <%@ include file="/WEB-INF/views/common/sessions-table.jspf" %>
    </div>
  </div>
  <div class="col-lg-4">
    <div class="card panel">
      <div class="card-header"><span>My Availability</span><a class="btn btn-sm btn-outline-primary" href="${ctx}/tutor/availability">Manage</a></div>
      <c:choose>
        <c:when test="${empty slots}"><div class="empty-state"><i class="bi bi-clock-history"></i>No slots yet. Learners cannot book you until you add some.</div></c:when>
        <c:otherwise><ul class="list-group list-group-flush">
          <c:forEach items="${slots}" var="a"><li class="list-group-item d-flex justify-content-between"><span>${a.dayOfWeek}</span><span class="text-muted">${a.startTime} - ${a.endTime}</span></li></c:forEach>
        </ul></c:otherwise>
      </c:choose>
    </div>
  </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
