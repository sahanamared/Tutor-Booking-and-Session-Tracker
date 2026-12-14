<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/common/tutor-details.jspf" %>
<a class="btn btn-primary" href="${ctx}/learner/book?tutorId=${tutor.tutorId}"><i class="bi bi-calendar-plus me-1"></i>Book a Session</a>
<a class="btn btn-outline-secondary" href="${ctx}/learner/tutors">Back to tutors</a>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
