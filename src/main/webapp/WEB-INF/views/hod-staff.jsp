<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<t:page title="Staff" active="staff">
  <div class="page-head">
    <div><h1>Staff</h1><p class="muted">Everyone in your department who can sign in.</p></div>
    <a class="btn btn-primary" href="${base}/hod/staff/new">Add someone</a>
  </div>
  <div class="card">
    <div class="table-wrap"><table>
      <thead><tr><th>Name</th><th>User name</th><th>Role</th><th></th></tr></thead>
      <tbody>
      <c:forEach var="s" items="${staff}">
        <tr>
          <td><c:out value="${s.name}"/> <span class="muted">(<c:out value="${s.initials}"/>)</span></td>
          <td><c:out value="${s.userName}"/></td>
          <td><c:out value="${s.role}"/></td>
          <td class="actions">
            <form method="post" action="${base}/hod/staff/reset" data-confirm="Give this person a new one-time password? Their old one stops working.">
              <t:csrf/><input type="hidden" name="user" value="${fn:escapeXml(s.userName)}">
              <button class="btn btn-small" type="submit">Reset password</button>
            </form>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table></div>
  </div>
</t:page>
