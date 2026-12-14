<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="row g-3 mb-4">
  <div class="col-sm-6 col-xl-3"><div class="stat-card"><div class="stat-icon bg-blue"><i class="bi bi-person-workspace"></i></div>
    <div><div class="stat-value">${totalTutors}</div><div class="stat-label">Total Tutors</div></div></div></div>
  <div class="col-sm-6 col-xl-3"><div class="stat-card"><div class="stat-icon bg-sky"><i class="bi bi-people"></i></div>
    <div><div class="stat-value">${totalLearners}</div><div class="stat-label">Total Learners</div></div></div></div>
  <div class="col-sm-6 col-xl-3"><div class="stat-card"><div class="stat-icon bg-indigo"><i class="bi bi-calendar-check"></i></div>
    <div><div class="stat-value">${totalSessions}</div><div class="stat-label">Total Sessions</div></div></div></div>
  <div class="col-sm-6 col-xl-3"><div class="stat-card"><div class="stat-icon bg-amber"><i class="bi bi-hourglass-split"></i></div>
    <div><div class="stat-value">${counts['Pending']}</div><div class="stat-label">Pending Bookings</div></div></div></div>
</div>
<div class="row g-3">
  <div class="col-lg-8">
    <div class="card panel">
      <div class="card-header"><span>Recent Booking Requests</span><a class="btn btn-sm btn-outline-primary" href="${ctx}/admin/sessions">View all</a></div>
      <c:set var="compact" value="true" scope="request"/>
      <%@ include file="/WEB-INF/views/common/sessions-table.jspf" %>
    </div>
  </div>
  <div class="col-lg-4">
    <div class="card panel">
      <div class="card-header">Session Status Overview</div>
      <div class="card-body">
        <canvas id="statusChart" height="220"></canvas>
        <ul class="list-group list-group-flush mt-3">
          <c:forEach items="${counts}" var="e">
            <li class="list-group-item d-flex justify-content-between px-0"><span class="badge status-${e.key}">${e.key}</span><strong>${e.value}</strong></li>
          </c:forEach>
        </ul>
      </div>
    </div>
  </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js"></script>
<script>
new Chart(document.getElementById('statusChart'), {
  type: 'doughnut',
  data: {
    labels: [<c:forEach items="${counts}" var="e" varStatus="v">'${e.key}'${v.last ? '' : ','}</c:forEach>],
    datasets: [{ data: [<c:forEach items="${counts}" var="e" varStatus="v">${e.value}${v.last ? '' : ','}</c:forEach>],
      backgroundColor: ['#f59e0b', '#1d5fd8', '#dc3545', '#16a34a', '#9ca3af'] }]
  },
  options: { plugins: { legend: { position: 'bottom' } } }
});
</script>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
