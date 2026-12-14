<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="d-flex justify-content-end mb-3"><a class="btn btn-primary" href="${ctx}/learner/tutors"><i class="bi bi-plus-circle me-1"></i>Book a Tutor</a></div>
<div class="row g-3 mb-4">
  <div class="col-sm-6 col-xl-3"><div class="stat-card"><div class="stat-icon bg-blue"><i class="bi bi-person-workspace"></i></div>
    <div><div class="stat-value">${availableTutors}</div><div class="stat-label">Available Tutors</div></div></div></div>
  <div class="col-sm-6 col-xl-3"><div class="stat-card"><div class="stat-icon bg-indigo"><i class="bi bi-journal-text"></i></div>
    <div><div class="stat-value">${totalBookings}</div><div class="stat-label">Total Bookings</div></div></div></div>
  <div class="col-sm-6 col-xl-3"><div class="stat-card"><div class="stat-icon bg-sky"><i class="bi bi-calendar-event"></i></div>
    <div><div class="stat-value">${upcoming}</div><div class="stat-label">Upcoming Sessions</div></div></div></div>
  <div class="col-sm-6 col-xl-3"><div class="stat-card"><div class="stat-icon bg-green"><i class="bi bi-check2-circle"></i></div>
    <div><div class="stat-value">${counts['Completed']}</div><div class="stat-label">Completed Sessions</div></div></div></div>
</div>
<div class="card panel">
  <div class="card-header"><span>Recent Booking History</span><a class="btn btn-sm btn-outline-primary" href="${ctx}/learner/bookings">View all</a></div>
  <c:set var="compact" value="true" scope="request"/>
  <%@ include file="/WEB-INF/views/common/sessions-table.jspf" %>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
