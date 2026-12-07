<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fp" uri="urn:faculty-portal" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<t:page title="Approvals" active="approvals">
  <h1>Leave approvals</h1>
  <p class="muted">Requests show here once every class is covered.</p>

  <c:if test="${empty queue.ready}"><div class="card"><p>Nothing is waiting for you.</p></div></c:if>
  <c:forEach var="v" items="${queue.ready}">
    <c:set var="r" value="${v.request}"/>
    <section class="card">
      <h2><c:out value="${v.person}"/>: <c:out value="${r.typeName}"/>, <c:out value="${fp:dayCount(r.days)}"/></h2>
      <p>${fp:date(r.startDate)}<c:if test="${r.endDate != r.startDate}"> to ${fp:date(r.endDate)}</c:if>
        · <c:out value="${r.reason}"/></p>
      <p class="muted">Reachable at: <c:out value="${r.address}"/>
        <c:if test="${not empty r.remark}"><br>Note: <c:out value="${r.remark}"/></c:if>
        <c:if test="${not empty v.slots}"><br>${fn:length(v.slots)} class<c:if test="${fn:length(v.slots) != 1}">es</c:if> covered:
          <c:forEach var="sv" items="${v.slots}" varStatus="i"><c:out value="${sv.slot.subject}"/> by <c:out value="${sv.colleague}"/><c:if test="${!i.last}">; </c:if></c:forEach>
        </c:if></p>
      <form class="actions-bar" method="post" action="${base}/hod/leave/decide">
        <t:csrf/><input type="hidden" name="id" value="${r.id}">
        <input name="remark" maxlength="200" placeholder="Remark (optional)" aria-label="Remark" class="remark-input">
        <button class="btn btn-primary" name="decision" value="approve" type="submit">Approve</button>
        <button class="btn btn-danger" name="decision" value="reject" type="submit">Reject</button>
      </form>
    </section>
  </c:forEach>

  <c:if test="${not empty queue.waiting}">
    <section class="card">
      <h2>Still arranging class cover</h2>
      <div class="table-wrap"><table class="stack">
        <thead><tr><th>Who</th><th>Leave</th><th>Dates</th><th>Cover</th></tr></thead>
        <tbody>
        <c:forEach var="v" items="${queue.waiting}">
          <tr><td data-label="Who"><c:out value="${v.person}"/></td><td data-label="Leave"><c:out value="${v.request.typeName}"/></td>
            <td data-label="Dates">${fp:date(v.request.startDate)}</td>
            <td data-label="Cover">${v.waitingCount} waiting<c:if test="${v.declinedCount > 0}">, ${v.declinedCount} declined</c:if></td></tr>
        </c:forEach>
        </tbody>
      </table></div>
    </section>
  </c:if>
</t:page>
