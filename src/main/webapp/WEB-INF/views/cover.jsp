<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fp" uri="urn:faculty-portal" %>
<t:page title="Class cover" active="cover">
  <h1>Class cover</h1>
  <p class="muted">Classes colleagues have asked you to take while they're on leave.</p>
  <div class="card">
    <c:choose>
      <c:when test="${empty requests}"><p>Nobody has asked you to cover a class.</p></c:when>
      <c:otherwise>
        <div class="table-wrap">
          <table class="stack">
            <thead><tr><th>When</th><th>Class</th><th>For</th><th>Answer</th></tr></thead>
            <tbody>
            <c:forEach var="q" items="${requests}">
              <c:set var="s" value="${q.slot}"/>
              <tr>
                <td data-label="When">${fp:date(s.date)}, <c:out value="${s.time}"/></td>
                <td data-label="Class"><c:out value="${s.subject}"/> · <c:out value="${s.semesterLabel}"/>
                  <c:if test="${not empty s.division}"> <c:out value="${s.division}"/></c:if>
                  <c:if test="${not empty s.room}"> · room <c:out value="${s.room}"/></c:if></td>
                <td data-label="For"><c:out value="${q.from}"/><br><small class="muted"><c:out value="${q.reason}"/></small></td>
                <td data-label="Answer" class="actions">
                  <c:choose>
                    <c:when test="${q.open}">
                      <form method="post" action="${pageContext.request.contextPath}/cover/answer">
                        <t:csrf/><input type="hidden" name="slot" value="${fn:escapeXml(s.key)}">
                        <button class="btn btn-small btn-primary" name="answer" value="accept" type="submit">I'll take it</button>
                        <button class="btn btn-small" name="answer" value="decline" type="submit">Can't</button>
                      </form>
                    </c:when>
                    <c:otherwise><t:status value="${s.status}"/></c:otherwise>
                  </c:choose>
                </td>
              </tr>
            </c:forEach>
            </tbody>
          </table>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</t:page>
