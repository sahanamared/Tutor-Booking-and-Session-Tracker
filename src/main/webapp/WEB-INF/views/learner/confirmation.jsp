<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="card panel" style="max-width:640px">
  <div class="card-body text-center">
    <div class="display-4 text-success"><i class="bi bi-check-circle-fill"></i></div>
    <h4 class="mt-2">Booking Submitted</h4>
    <p class="text-muted">Reference #${booking.sessionId}. Your request is <span class="badge status-${booking.sessionStatus}">${booking.sessionStatus}</span> until the tutor responds.</p>
    <table class="table text-start mb-3">
      <tr><th style="width:35%">Tutor</th><td><c:out value="${booking.tutorName}"/></td></tr>
      <tr><th>Subject</th><td><c:out value="${booking.subject}"/></td></tr>
      <tr><th>Date</th><td>${booking.sessionDate}</td></tr>
      <tr><th>Time</th><td>${booking.startTime} - ${booking.endTime} (${booking.duration} min)</td></tr>
      <tr><th>Total Amount</th><td class="fw-bold">&#8377;<fmt:formatNumber value="${booking.totalAmount}" minFractionDigits="2" maxFractionDigits="2"/></td></tr>
      <c:if test="${not empty booking.remarks}"><tr><th>Notes</th><td><c:out value="${booking.remarks}"/></td></tr></c:if>
    </table>
    <a class="btn btn-primary" href="${ctx}/learner/bookings">View My Bookings</a>
    <a class="btn btn-outline-secondary" href="${ctx}/learner/tutors">Book another</a>
  </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
