<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fp" uri="urn:faculty-portal" %>
<t:page title="Apply for leave" active="leave">
  <div class="page-head">
    <div>
      <h1>Apply for leave</h1>
      <p class="muted">Colleagues who cover your classes are asked first. Then it goes to your head of department.</p>
    </div>
  </div>

  <div class="grid">
    <c:forEach var="b" items="${balances}">
      <div class="card">
        <div class="stat">${empty b.left ? '∞' : fp:days(b.left)}<small> left</small></div>
        <div class="muted"><c:out value="${b.label}"/></div>
      </div>
    </c:forEach>
  </div>

  <form method="post" action="${pageContext.request.contextPath}/leave/apply">
    <t:csrf/>
    <div class="card">
      <h2>Your leave</h2>
      <div class="row">
        <label>Type
          <select name="kind" id="kind" required>
            <c:forEach var="k" items="${kinds}">
              <option value="${k.name}" ${form.kind == k.name ? 'selected' : ''}><c:out value="${k.label}"/></option>
            </c:forEach>
          </select>
        </label>
        <label>First day <input type="date" name="start" required value="${fn:escapeXml(form.start)}"></label>
        <label id="end-field">Last day <input type="date" name="end" value="${fn:escapeXml(form.end)}"></label>
      </div>
      <div class="row">
        <label>Reason <input name="reason" required maxlength="200" value="${fn:escapeXml(form.reason)}"></label>
        <label>Where you can be reached <input name="address" required maxlength="200" value="${fn:escapeXml(form.address)}"></label>
      </div>
      <label>Note for your head of department <span class="hint">Optional</span>
        <textarea name="remark" maxlength="200">${fn:escapeXml(form.remark)}</textarea>
      </label>
    </div>

    <div class="card">
      <h2>Classes to cover</h2>
      <p class="muted">Add each class you'll miss and who you'd like to take it. Leave this empty if you have none.</p>
      <datalist id="subject-names">
        <c:forEach var="s" items="${subjects}"><option value="${fn:escapeXml(s)}"></c:forEach>
      </datalist>
      <div id="slots">
        <c:choose>
          <c:when test="${not empty form.slots}">
            <c:forEach var="s" items="${form.slots}"><t:slot slot="${s}" colleagues="${colleagues}"/></c:forEach>
          </c:when>
          <c:otherwise><t:slot colleagues="${colleagues}"/></c:otherwise>
        </c:choose>
      </div>
      <template id="slot-template"><t:slot colleagues="${colleagues}"/></template>
      <button class="btn" type="button" id="add-slot" hidden>Add another class</button>
    </div>

    <div class="actions-bar">
      <button class="btn btn-primary" type="submit">Send request</button>
      <a class="btn" href="${pageContext.request.contextPath}/leave">Cancel</a>
    </div>
  </form>
</t:page>
