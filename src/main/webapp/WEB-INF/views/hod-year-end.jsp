<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:page title="End of year" active="home">
  <h1>Start a new leave year</h1>
  <div class="card">
    <p>This saves your department's leave requests and class cover under <strong><c:out value="${label}"/></strong>,
      clears them from the current lists, and gives everyone a full balance again. People can still see saved terms on their leave page.</p>
    <c:if test="${pending > 0}">
      <div class="note note-error">${pending} request${pending == 1 ? ' is' : 's are'} still pending. They'll be saved as pending.</div>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/hod/year-end" data-confirm="Start a new leave year now?">
      <t:csrf/>
      <div class="actions-bar">
        <button class="btn btn-primary" type="submit">Save and start a new year</button>
        <a class="btn" href="${pageContext.request.contextPath}/">Not now</a>
      </div>
    </form>
  </div>
</t:page>
