<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<t:page title="Something went wrong">
  <div class="card">
    <c:choose>
      <c:when test="${code == 403}"><h1>That page isn't for your role</h1>
        <p>Ask your head of department if you think you need it.</p></c:when>
      <c:when test="${code == 404 || code == 405}"><h1>Page not found</h1>
        <p>The link may be old.</p></c:when>
      <c:otherwise><h1>Something went wrong</h1>
        <p>Nothing was changed. Please try again, and tell the portal admin if it keeps happening.</p></c:otherwise>
    </c:choose>
    <a class="btn" href="${pageContext.request.contextPath}/">Go to the start page</a>
  </div>
</t:page>
