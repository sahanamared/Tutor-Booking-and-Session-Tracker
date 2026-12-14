<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="card panel">
  <div class="card-header">Pending Booking Requests (${fn:length(sessionList)})</div>
  <%@ include file="/WEB-INF/views/common/sessions-table.jspf" %>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
