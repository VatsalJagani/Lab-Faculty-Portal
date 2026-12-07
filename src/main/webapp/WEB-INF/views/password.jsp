<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:page title="Change password">
  <h1>Change password</h1>
  <p class="muted">Use at least 10 characters. A short sentence is easy to remember and hard to guess.</p>
  <div class="card">
    <form class="stack" method="post" action="${pageContext.request.contextPath}/account/password">
      <t:csrf/>
      <label>Current password
        <input name="current" type="password" autocomplete="current-password" required maxlength="128">
      </label>
      <label>New password
        <input name="next" type="password" autocomplete="new-password" required minlength="10" maxlength="128">
      </label>
      <label>New password again
        <input name="repeat" type="password" autocomplete="new-password" required minlength="10" maxlength="128">
      </label>
      <div class="actions-bar"><button class="btn btn-primary" type="submit">Change password</button></div>
    </form>
  </div>
</t:page>
