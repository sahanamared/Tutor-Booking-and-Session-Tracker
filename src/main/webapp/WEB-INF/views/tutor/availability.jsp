<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="row g-3">
  <div class="col-lg-4">
    <div class="card panel"><div class="card-header">Add Weekly Slot</div><div class="card-body">
      <form method="post" action="${ctx}/tutor/availability/add" class="needs-validation" novalidate>
        <div class="mb-3"><label class="form-label">Day *</label>
          <select name="dayOfWeek" class="form-select" required>
            <option value="">Select day...</option>
            <c:forEach var="d" items="${fn:split('Monday,Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday', ',')}"><option value="${d}">${d}</option></c:forEach>
          </select><div class="invalid-feedback">Please select a day.</div></div>
        <div class="mb-3"><label class="form-label">Start time *</label><input type="time" id="slotStart" name="startTime" class="form-control" required><div class="invalid-feedback">Required.</div></div>
        <div class="mb-3"><label class="form-label">End time *</label><input type="time" id="slotEnd" name="endTime" class="form-control" required><div class="invalid-feedback">End must be after start.</div></div>
        <button class="btn btn-primary w-100"><i class="bi bi-plus-lg me-1"></i>Add Slot</button>
      </form>
    </div></div>
  </div>
  <div class="col-lg-8">
    <div class="card panel"><div class="card-header">My Available Slots</div>
      <c:choose>
        <c:when test="${empty slots}"><div class="empty-state"><i class="bi bi-clock-history"></i>No slots added yet.</div></c:when>
        <c:otherwise>
          <div class="table-responsive"><table class="table align-middle mb-0">
            <thead><tr><th>Day</th><th>From</th><th>To</th><th class="text-end">Action</th></tr></thead>
            <tbody><c:forEach items="${slots}" var="a"><tr>
              <td>${a.dayOfWeek}</td><td>${a.startTime}</td><td>${a.endTime}</td>
              <td class="text-end">
                <form method="post" action="${ctx}/tutor/availability/delete" class="d-inline js-confirm" data-message="Remove this slot?">
                  <input type="hidden" name="id" value="${a.availabilityId}">
                  <button class="btn btn-sm btn-outline-danger"><i class="bi bi-trash"></i></button>
                </form></td></tr></c:forEach></tbody>
          </table></div>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
