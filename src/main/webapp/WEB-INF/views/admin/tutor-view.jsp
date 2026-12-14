<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/common/tutor-details.jspf" %>
<a class="btn btn-primary" href="${ctx}/admin/tutors/form?id=${tutor.tutorId}"><i class="bi bi-pencil me-1"></i>Edit</a>
<a class="btn btn-outline-secondary" href="${ctx}/admin/tutors">Back to list</a>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
