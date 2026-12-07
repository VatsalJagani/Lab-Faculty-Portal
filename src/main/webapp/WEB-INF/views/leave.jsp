<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fp" uri="urn:faculty-portal" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<t:page title="My leave" active="leave">
  <div class="page-head">
    <div><h1>My leave</h1><p class="muted">This year's requests and who is covering your classes.</p></div>
    <a class="btn btn-primary" href="${base}/leave/apply">Apply for leave</a>
  </div>

  <c:if test="${empty requests}">
    <div class="card"><p>No requests this year.</p></div>
  </c:if>

  <c:forEach var="v" items="${requests}">
    <c:set var="r" value="${v.request}"/>
    <section class="card">
      <div class="page-head">
        <div>
          <h2><c:out value="${r.typeName}"/>, <c:out value="${fp:dayCount(r.days)}"/> <t:status value="${r.status}"/></h2>
          <p class="muted">${fp:date(r.startDate)}<c:if test="${r.endDate != r.startDate}"> to ${fp:date(r.endDate)}</c:if>
            · <c:out value="${r.reason}"/></p>
          <c:if test="${r.pending && v.waitingCount > 0}"><p>Waiting for ${v.waitingCount} colleague${v.waitingCount == 1 ? '' : 's'} to answer.</p></c:if>
          <c:if test="${r.pending && v.declinedCount > 0}"><p>A colleague declined a class. Ask someone else below.</p></c:if>
          <c:if test="${r.pending && v.ready}"><p>Every class is covered. Waiting for your head of department.</p></c:if>
          <c:if test="${not empty r.hodRemark}"><p>Head of department: <c:out value="${r.hodRemark}"/></p></c:if>
        </div>
        <c:if test="${r.pending}">
          <form method="post" action="${base}/leave/cancel" data-confirm="Cancel this request? The days go back to your balance.">
            <t:csrf/><input type="hidden" name="id" value="${r.id}">
            <button class="btn btn-small btn-danger" type="submit">Cancel request</button>
          </form>
        </c:if>
      </div>
      <c:if test="${not empty v.slots}">
        <div class="table-wrap">
          <table class="stack">
            <thead><tr><th>When</th><th>Class</th><th>Covered by</th><th>Status</th></tr></thead>
            <tbody>
            <c:forEach var="sv" items="${v.slots}">
              <c:set var="s" value="${sv.slot}"/>
              <tr>
                <td data-label="When">${fp:date(s.date)}, <c:out value="${s.time}"/></td>
                <td data-label="Class"><c:out value="${s.subject}"/> · <c:out value="${s.semesterLabel}"/>
                  <c:if test="${not empty s.division}"> <c:out value="${s.division}"/></c:if>
                  <c:if test="${not empty s.room}"> · room <c:out value="${s.room}"/></c:if></td>
                <td data-label="Covered by"><c:out value="${sv.colleague}"/></td>
                <td data-label="Status">
                  <t:status value="${s.status}"/>
                  <c:if test="${r.pending && s.rejected}">
                    <form class="actions-bar" method="post" action="${base}/leave/reassign">
                      <t:csrf/><input type="hidden" name="slot" value="${fn:escapeXml(s.key)}">
                      <select name="faculty" required aria-label="Ask someone else">
                        <option value="">Ask someone else</option>
                        <c:forEach var="p" items="${colleagues}">
                          <option value="${p.id}"><c:out value="${p.name}"/></option>
                        </c:forEach>
                      </select>
                      <button class="btn btn-small" type="submit">Ask</button>
                    </form>
                  </c:if>
                </td>
              </tr>
            </c:forEach>
            </tbody>
          </table>
        </div>
      </c:if>
    </section>
  </c:forEach>

  <c:if test="${not empty pastTerms}">
    <section class="card">
      <h2>Earlier terms</h2>
      <form class="actions-bar" method="get" action="${base}/leave">
        <select name="term" aria-label="Term">
          <c:forEach var="term" items="${pastTerms}">
            <option value="${fn:escapeXml(term)}" ${term == requestScope.term ? 'selected' : ''}><c:out value="${term}"/></option>
          </c:forEach>
        </select>
        <button class="btn" type="submit">Show</button>
      </form>
      <c:if test="${not empty past}">
        <div class="table-wrap">
          <table class="stack">
            <thead><tr><th>Type</th><th>Dates</th><th class="num">Days</th><th>Reason</th><th>Status</th></tr></thead>
            <tbody>
            <c:forEach var="p" items="${past}">
              <tr><td data-label="Type"><c:out value="${p.type}"/></td><td data-label="Dates">${fp:date(p.start)} to ${fp:date(p.end)}</td>
                <td data-label="Days" class="num">${fp:days(p.days)}</td><td data-label="Reason"><c:out value="${p.reason}"/></td><td data-label="Status"><t:status value="${p.status}"/></td></tr>
            </c:forEach>
            </tbody>
          </table>
        </div>
      </c:if>
    </section>
  </c:if>
</t:page>
