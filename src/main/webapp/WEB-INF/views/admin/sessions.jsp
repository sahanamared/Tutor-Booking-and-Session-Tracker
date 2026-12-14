<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/common/session-filters.jspf" %>
<div class="card panel"><div class="card-header">All Sessions (${fn:length(sessionList)})</div>
  <%@ include file="/WEB-INF/views/common/sessions-table.jspf" %>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
