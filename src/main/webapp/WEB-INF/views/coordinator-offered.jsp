<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<t:page title="Offered subjects" active="coordinator">
  <h1>Offered subjects</h1>
  <t:coordinator-tabs tab="offered"/>
  <form class="actions-bar card" method="get" action="${base}/coordinator/offered">
    <select name="term" aria-label="Term">
      <c:forEach var="term" items="${terms}">
        <option value="${term.value}" ${term == shown ? 'selected' : ''}><c:out value="${term.label}"/></option>
      </c:forEach>
    </select>
    <button class="btn" type="submit">Show</button>
  </form>
  <form method="post" action="${base}/coordinator/offered">
    <t:csrf/><input type="hidden" name="term" value="${shown.value}">
    <c:forEach var="entry" items="${catalogue}">
      <fieldset class="card">
        <legend><c:out value="${entry.key}"/></legend>
        <div class="choices">
          <c:forEach var="s" items="${entry.value}">
            <label class="check"><input type="checkbox" name="subject" value="${s.id}" ${s.offered ? 'checked' : ''}>
              <span><c:out value="${s.name}"/><small><c:out value="${s.code}"/></small></span></label>
          </c:forEach>
        </div>
      </fieldset>
    </c:forEach>
    <div class="actions-bar"><button class="btn btn-primary" type="submit">Save offered subjects</button></div>
  </form>
</t:page>
