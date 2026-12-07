<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<t:page title="Who picked what" active="coordinator">
  <h1>Who picked what</h1>
  <t:coordinator-tabs tab="report"/>
  <form class="actions-bar card no-print" method="get" action="${base}/coordinator/report">
    <select name="view" aria-label="View">
      <option value="subject" ${view == 'subject' ? 'selected' : ''}>By subject</option>
      <option value="faculty" ${view == 'faculty' ? 'selected' : ''}>By person</option>
      <option value="slot" ${view == 'slot' ? 'selected' : ''}>By time of day</option>
    </select>
    <select name="term" aria-label="Term">
      <c:forEach var="term" items="${terms}">
        <option value="${term.value}" ${term == shown ? 'selected' : ''}><c:out value="${term.label}"/></option>
      </c:forEach>
    </select>
    <button class="btn" type="submit">Show</button>
    <button class="btn" type="button" data-print>Print</button>
  </form>
  <div class="card">
    <div class="table-wrap"><table>
      <thead><tr><th>${view == 'subject' ? 'Subject' : view == 'faculty' ? 'Person' : 'Time of day'}</th>
        <th>${view == 'faculty' ? 'Subjects' : 'People'}</th></tr></thead>
      <tbody>
      <c:forEach var="row" items="${rows}">
        <tr><td><c:out value="${row.key}"/><c:if test="${not empty row.detail}"><small class="muted after"><c:out value="${row.detail}"/></small></c:if></td>
          <td><c:choose><c:when test="${empty row.values}"><span class="muted">Nobody yet</span></c:when>
            <c:otherwise><span class="chips"><c:forEach var="v" items="${row.values}"><span class="chip"><c:out value="${v}"/></span></c:forEach></span></c:otherwise>
          </c:choose></td></tr>
      </c:forEach>
      </tbody>
    </table></div>
  </div>
</t:page>
