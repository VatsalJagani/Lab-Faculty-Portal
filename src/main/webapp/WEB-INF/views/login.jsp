<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<t:page title="Sign in">
  <div class="login-wrap">
    <div class="card login">
      <h1>Faculty Portal</h1>
      <p class="muted">Leave, class cover and subject preferences in one place.</p>
      <form class="stack" method="post" action="${pageContext.request.contextPath}/login">
        <t:csrf/>
        <label>User name
          <input name="username" autocomplete="username" required autofocus maxlength="30"
                 value="${fn:escapeXml(username)}">
        </label>
        <label>Password
          <input name="password" type="password" autocomplete="current-password" required maxlength="128">
        </label>
        <button class="btn btn-primary" type="submit">Sign in</button>
        <p class="muted">Forgot your password? Your head of department can give you a new one.</p>
      </form>
    </div>
  </div>
</t:page>
