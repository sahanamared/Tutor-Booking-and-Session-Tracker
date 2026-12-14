<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="card panel mb-3"><div class="card-body">
  <form method="get" action="${ctx}/admin/learners" class="row g-2">
    <div class="col-md-10"><input type="text" name="q" class="form-control" placeholder="Search by name, email, phone or preferred subject" value="<c:out value='${param.q}'/>"></div>
    <div class="col-md-2 d-flex gap-2">
      <button class="btn btn-primary flex-fill"><i class="bi bi-search"></i> Search</button>
      <a class="btn btn-outline-secondary" href="${ctx}/admin/learners" title="Clear search"><i class="bi bi-x-lg"></i></a>
    </div>
  </form>
</div></div>
<div class="card panel">
  <div class="card-header"><span>Learners (${fn:length(learners)})</span><a class="btn btn-sm btn-primary" href="${ctx}/admin/learners/form"><i class="bi bi-plus-lg"></i> Add Learner</a></div>
  <c:choose>
    <c:when test="${empty learners}"><div class="empty-state"><i class="bi bi-person-x"></i>No learners found.</div></c:when>
    <c:otherwise>
      <div class="table-responsive"><table class="table table-hover align-middle mb-0">
        <thead><tr><th>#</th><th>Name</th><th>Contact</th><th>Education</th><th>Preferred Subject</th><th>Joined</th><th class="text-end">Actions</th></tr></thead>
        <tbody>
        <c:forEach items="${learners}" var="l">
          <tr>
            <td>${l.learnerId}</td>
            <td><strong><c:out value="${l.fullName}"/></strong></td>
            <td><c:out value="${l.email}"/><div class="small text-muted"><c:out value="${l.phone}"/></div></td>
            <td><c:out value="${l.educationLevel}"/></td>
            <td><c:out value="${l.preferredSubject}"/></td>
            <td><fmt:formatDate value="${l.createdAt}" pattern="dd MMM yyyy"/></td>
            <td class="text-end text-nowrap">
              <a class="btn btn-sm btn-outline-secondary" href="${ctx}/admin/learners/view?id=${l.learnerId}" title="View"><i class="bi bi-eye"></i></a>
              <a class="btn btn-sm btn-outline-primary" href="${ctx}/admin/learners/form?id=${l.learnerId}" title="Edit"><i class="bi bi-pencil"></i></a>
              <form method="post" action="${ctx}/admin/learners/delete" class="d-inline js-confirm" data-message="Delete learner ${fn:escapeXml(l.fullName)}? All of their sessions will be deleted too.">
                <input type="hidden" name="id" value="${l.learnerId}">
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
