<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<t:page title="Subjects" active="subjects">
  <h1>Subject preferences</h1>
  <c:choose>
    <c:when test="${empty open}">
      <p class="muted">Preferences are closed. Here are the subjects offered in each term.</p>
      <form class="actions-bar card" method="get" action="${base}/subjects">
        <select name="term" aria-label="Term">
          <c:forEach var="term" items="${terms}">
            <option value="${term.value}" ${term == shown ? 'selected' : ''}><c:out value="${term.label}"/></option>
          </c:forEach>
        </select>
        <button class="btn" type="submit">Show</button>
      </form>
      <c:forEach var="entry" items="${catalogue}">
        <section class="card">
          <h2><c:out value="${entry.key}"/></h2>
          <ul class="list-plain">
            <c:forEach var="s" items="${entry.value}">
              <li><c:out value="${s.name}"/> <span class="muted">(<c:out value="${s.code}"/>)</span></li>
            </c:forEach>
          </ul>
        </section>
      </c:forEach>
    </c:when>
    <c:otherwise>
      <p class="muted">Open for the <c:out value="${fn:toLowerCase(open.label)}"/>. Pick at least ${min} subjects you'd like to teach, and when.
        You can change this until the coordinator closes it.</p>
      <form method="post" action="${base}/subjects">
        <t:csrf/>
        <c:forEach var="entry" items="${catalogue}">
          <fieldset class="card">
            <legend><c:out value="${entry.key}"/></legend>
            <div class="choices">
              <c:forEach var="s" items="${entry.value}">
                <label class="check">
                  <input type="checkbox" name="subject" value="${s.id}" ${choices.subjects.contains(s.id) ? 'checked' : ''}>
                  <span><c:out value="${s.name}"/><small><c:out value="${s.code}"/></small></span>
                </label>
              </c:forEach>
            </div>
          </fieldset>
        </c:forEach>
        <fieldset class="card">
          <legend>When you'd like to teach</legend>
          <div class="actions-bar">
            <c:forEach var="slot" items="${slots}">
              <label class="check"><input type="radio" name="slot" value="${slot}" required ${choices.slot == slot ? 'checked' : ''}> ${slot}</label>
            </c:forEach>
          </div>
        </fieldset>
        <div class="actions-bar">
          <button class="btn btn-primary" type="submit">Save preferences</button>
          <span class="muted"><span id="picked-count">${fn:length(choices.subjects)}</span> picked</span>
        </div>
      </form>
    </c:otherwise>
  </c:choose>
</t:page>
