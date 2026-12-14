<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<ul class="nav nav-pills mb-3">
  <li class="nav-item"><a class="nav-link ${view eq 'all' ? 'active' : ''}" href="${ctx}/learner/bookings">Booking History</a></li>
  <li class="nav-item"><a class="nav-link ${view eq 'upcoming' ? 'active' : ''}" href="${ctx}/learner/bookings?view=upcoming">Upcoming</a></li>
  <li class="nav-item"><a class="nav-link ${view eq 'completed' ? 'active' : ''}" href="${ctx}/learner/bookings?view=completed">Completed</a></li>
</ul>
<%@ include file="/WEB-INF/views/common/session-filters.jspf" %>
<div class="card panel"><div class="card-header">My Bookings (${fn:length(sessionList)})</div>
  <%@ include file="/WEB-INF/views/common/sessions-table.jspf" %>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
