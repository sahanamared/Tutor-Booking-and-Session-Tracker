<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="card panel mb-3"><div class="card-body">
  <form method="get" action="${ctx}/admin/tutors" class="row g-2">
    <div class="col-md-3"><input type="text" name="q" class="form-control" placeholder="Search name / qualification" value="<c:out value='${param.q}'/>"></div>
    <div class="col-md-3">
      <select name="subject" class="form-select"><option value="">All specializations</option>
        <c:forEach items="${subjects}" var="sub"><option value="${sub}" ${param.subject eq sub ? 'selected' : ''}><c:out value="${sub}"/></option></c:forEach>
      </select>
    </div>
    <div class="col-md-2"><input type="number" name="minExp" min="0" class="form-control" placeholder="Min experience (yrs)" value="<c:out value='${param.minExp}'/>"></div>
    <div class="col-md-2"><input type="number" name="maxRate" min="0" step="0.01" class="form-control" placeholder="Max rate (&#8377;/hr)" value="<c:out value='${param.maxRate}'/>"></div>
    <div class="col-md-2 d-flex gap-2">
      <button class="btn btn-primary flex-fill"><i class="bi bi-search"></i></button>
      <a class="btn btn-outline-secondary" href="${ctx}/admin/tutors" title="Clear search"><i class="bi bi-x-lg"></i></a>
    </div>
  </form>
</div></div>
<div class="card panel">
  <div class="card-header"><span>Tutors (${fn:length(tutors)})</span><a class="btn btn-sm btn-primary" href="${ctx}/admin/tutors/form"><i class="bi bi-plus-lg"></i> Add Tutor</a></div>
  <c:choose>
    <c:when test="${empty tutors}"><div class="empty-state"><i class="bi bi-person-x"></i>No tutors found.</div></c:when>
    <c:otherwise>
      <div class="table-responsive"><table class="table table-hover align-middle mb-0">
        <thead><tr><th>#</th><th>Name</th><th>Contact</th><th>Subjects</th><th>Exp.</th><th>Rate</th><th class="text-end">Actions</th></tr></thead>
        <tbody>
        <c:forEach items="${tutors}" var="t">
          <tr>
            <td>${t.tutorId}</td>
            <td><strong><c:out value="${t.fullName}"/></strong><div class="small text-muted"><c:out value="${t.qualification}"/></div></td>
            <td><c:out value="${t.email}"/><div class="small text-muted"><c:out value="${t.phone}"/></div></td>
            <td><c:forEach var="sub" items="${fn:split(t.specialization, ',')}"><span class="badge bg-primary-subtle text-primary-emphasis me-1"><c:out value="${fn:trim(sub)}"/></span></c:forEach></td>
            <td>${t.experienceYears} yrs</td>
            <td>&#8377;<fmt:formatNumber value="${t.hourlyRate}" maxFractionDigits="2"/></td>
            <td class="text-end text-nowrap">
              <a class="btn btn-sm btn-outline-secondary" href="${ctx}/admin/tutors/view?id=${t.tutorId}" title="View"><i class="bi bi-eye"></i></a>
              <a class="btn btn-sm btn-outline-primary" href="${ctx}/admin/tutors/form?id=${t.tutorId}" title="Edit"><i class="bi bi-pencil"></i></a>
              <form method="post" action="${ctx}/admin/tutors/delete" class="d-inline js-confirm" data-message="Delete tutor ${fn:escapeXml(t.fullName)}? All of their sessions will be deleted too.">
                <input type="hidden" name="id" value="${t.tutorId}">
                <button class="btn btn-sm btn-outline-danger" title="Delete"><i class="bi bi-trash"></i></button>
              </form>
            </td>
          </tr>
        </c:forEach>
        </tbody>
      </table></div>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
