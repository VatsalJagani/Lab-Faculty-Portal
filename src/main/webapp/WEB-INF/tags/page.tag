<%@ tag pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="active" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<c:set var="me" value="${sessionScope.user}"/>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>${fn:escapeXml(title)} · Faculty Portal</title>
  <link rel="icon" href="${base}/favicon.svg" type="image/svg+xml">
  <link rel="stylesheet" href="${base}/assets/app.css">
  <script src="${base}/assets/app.js" defer></script>
</head>
<body>
<a class="skip" href="#main">Skip to content</a>
<c:if test="${not empty me}">
  <header class="top">
    <div class="top-inner">
      <a class="brand" href="${base}/"><img src="${base}/favicon.svg" alt=""> Faculty Portal</a>
      <nav class="nav" aria-label="Main">
        <a href="${base}/" ${active == 'home' ? 'aria-current="page"' : ''}>Home</a>
        <a href="${base}/leave" ${active == 'leave' ? 'aria-current="page"' : ''}>My leave</a>
        <a href="${base}/cover" ${active == 'cover' ? 'aria-current="page"' : ''}>Class cover</a>
        <c:if test="${me.teaching}">
          <a href="${base}/subjects" ${active == 'subjects' ? 'aria-current="page"' : ''}>Subjects</a>
        </c:if>
        <c:if test="${me.hod}">
          <a href="${base}/hod/leave" ${active == 'approvals' ? 'aria-current="page"' : ''}>Approvals</a>
          <a href="${base}/hod/history" ${active == 'history' ? 'aria-current="page"' : ''}>Leave history</a>
          <a href="${base}/hod/staff" ${active == 'staff' ? 'aria-current="page"' : ''}>Staff</a>
        </c:if>
        <c:if test="${me.coordinator}">
          <a href="${base}/coordinator/window" ${active == 'coordinator' ? 'aria-current="page"' : ''}>Coordinator</a>
        </c:if>
      </nav>
      <div class="who">
        <a href="${base}/account/password" title="Change password"><c:out value="${me.displayName}"/></a>
        <form method="post" action="${base}/logout">
          <input type="hidden" name="csrf" value="${fn:escapeXml(sessionScope.csrf)}">
          <button class="btn btn-small" type="submit">Sign out</button>
        </form>
      </div>
    </div>
  </header>
</c:if>
<main id="main">
  <c:if test="${not empty sessionScope.flash}">
    <c:set var="flash" value="${sessionScope.flash}"/>
    <div class="note note-${fn:escapeXml(flash.kind)}" role="status">
      <c:out value="${flash.text}"/>
      <c:if test="${not empty flash.secret}">
        <div class="secret"><c:out value="${flash.secret}"/></div>
        <small>This is shown once. It isn't stored anywhere you can see it again.</small>
      </c:if>
    </div>
    <c:remove var="flash" scope="session"/>
  </c:if>
  <c:if test="${not empty requestScope.error}">
    <div class="note note-error" role="alert"><c:out value="${requestScope.error}"/></div>
  </c:if>
  <jsp:doBody/>
</main>
</body>
</html>
