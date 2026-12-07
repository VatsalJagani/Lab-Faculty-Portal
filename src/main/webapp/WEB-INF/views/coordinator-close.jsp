<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:page title="End of term" active="coordinator">
  <h1>End of term</h1>
  <t:coordinator-tabs tab="close"/>
  <div class="card">
    <p>This saves your department's preferences under <strong><c:out value="${label}"/></strong> and clears them,
      so everyone starts fresh next term.</p>
    <form method="post" action="${pageContext.request.contextPath}/coordinator/close-term" data-confirm="Save and clear everyone's preferences now?">
      <t:csrf/>
      <div class="actions-bar">
        <button class="btn btn-primary" type="submit">Save and clear</button>
        <a class="btn" href="${pageContext.request.contextPath}/coordinator/window">Not now</a>
      </div>
    </form>
  </div>
</t:page>
