<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:page title="Subject preferences" active="coordinator">
  <h1>Subject preferences</h1>
  <t:coordinator-tabs tab="window"/>
  <div class="card">
    <p>Right now preferences are <strong><c:out value="${empty open ? 'closed' : 'open for the '.concat(open.label.toLowerCase())}"/></strong>.</p>
    <form class="stack" method="post" action="${pageContext.request.contextPath}/coordinator/window">
      <t:csrf/>
      <label class="check"><input type="radio" name="window" value="odd" ${open.value == 'odd' ? 'checked' : ''}> Open for the odd term (semesters 1, 3, 5, 7)</label>
      <label class="check"><input type="radio" name="window" value="even" ${open.value == 'even' ? 'checked' : ''}> Open for the even term (semesters 2, 4, 6, 8)</label>
      <label class="check"><input type="radio" name="window" value="closed" ${empty open ? 'checked' : ''}> Closed</label>
      <div class="actions-bar"><button class="btn btn-primary" type="submit">Save</button></div>
    </form>
  </div>
</t:page>
