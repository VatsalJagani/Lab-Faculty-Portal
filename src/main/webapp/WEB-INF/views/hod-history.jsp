<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fp" uri="urn:faculty-portal" %>
<t:page title="Leave history" active="history">
  <h1>Leave history</h1>
  <div class="card">
    <form class="actions-bar" method="get" action="${pageContext.request.contextPath}/hod/history">
      <select name="user" aria-label="Person" required>
        <option value="">Pick someone</option>
        <c:forEach var="s" items="${staff}">
          <option value="${fn:escapeXml(s.userName)}" ${s.userName == selected ? 'selected' : ''}><c:out value="${s.name}"/> (<c:out value="${s.initials}"/>)</option>
        </c:forEach>
      </select>
      <button class="btn" type="submit">Show</button>
    </form>
  </div>
  <c:if test="${not empty history}">
    <section class="card">
      <h2><c:out value="${history.person}"/></h2>
      <c:choose>
        <c:when test="${empty history.requests}"><p>No requests this year.</p></c:when>
        <c:otherwise>
          <div class="table-wrap"><table class="stack">
            <thead><tr><th>Type</th><th>Dates</th><th class="num">Days</th><th>Reason</th><th>Status</th></tr></thead>
            <tbody>
            <c:forEach var="v" items="${history.requests}">
              <c:set var="r" value="${v.request}"/>
              <tr><td data-label="Type"><c:out value="${r.typeName}"/></td><td data-label="Dates">${fp:date(r.startDate)} to ${fp:date(r.endDate)}</td>
                <td data-label="Days" class="num">${fp:days(r.days)}</td><td data-label="Reason"><c:out value="${r.reason}"/></td><td data-label="Status"><t:status value="${r.status}"/></td></tr>
            </c:forEach>
            </tbody>
          </table></div>
        </c:otherwise>
      </c:choose>
    </section>
  </c:if>
</t:page>
