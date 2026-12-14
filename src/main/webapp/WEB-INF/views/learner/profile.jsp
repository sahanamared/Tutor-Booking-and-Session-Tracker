<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<c:set var="pwRequired" value="false" scope="request"/>
<div class="card panel"><div class="card-body">
  <%@ include file="/WEB-INF/views/common/errors.jspf" %>
  <form method="post" action="${ctx}/learner/profile/save" class="needs-validation" novalidate>
    <input type="hidden" name="learnerId" value="${learner.learnerId}">
    <%@ include file="/WEB-INF/views/common/learner-fields.jspf" %>
    <div class="mt-4"><button class="btn btn-primary" type="submit"><i class="bi bi-save me-1"></i>Update Profile</button></div>
  </form>
</div></div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
