<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<t:page title="Add someone" active="staff">
  <h1>Add someone</h1>
  <p class="muted">They get a user name and a one-time password to change after signing in.</p>
  <div class="card">
    <form class="stack" method="post" action="${pageContext.request.contextPath}/hod/staff/new">
      <t:csrf/>
      <div class="row">
        <label>Title
          <select name="salutation">
            <c:forEach var="o" items="${['Prof.', 'Dr.', 'Mr.', 'Ms.', 'Mx.']}">
              <option ${form.salutation == o ? 'selected' : ''}>${o}</option>
            </c:forEach>
          </select>
        </label>
        <label>First name <input name="first" required maxlength="50" value="${fn:escapeXml(form.first)}"></label>
      </div>
      <div class="row">
        <label>Middle name <span class="hint">Optional</span><input name="middle" maxlength="50" value="${fn:escapeXml(form.middle)}"></label>
        <label>Last name <input name="last" required maxlength="50" value="${fn:escapeXml(form.last)}"></label>
      </div>
      <div class="row">
        <label>Gender
          <select name="gender" required>
            <option value="F" ${form.gender == 'F' ? 'selected' : ''}>Female</option>
            <option value="M" ${form.gender == 'M' ? 'selected' : ''}>Male</option>
          </select>
        </label>
        <label>Staff
          <select name="role" required>
            <option value="teaching" ${form.role == 'teaching' ? 'selected' : ''}>Teaching</option>
            <option value="nontech" ${form.role == 'nontech' ? 'selected' : ''}>Non-teaching</option>
          </select>
        </label>
      </div>
      <div class="row">
        <label>Designation
          <select name="designation" required>
            <c:forEach var="o" items="${['Professor', 'Associate Professor', 'Assistant Professor', 'Non-Technical Staff']}">
              <option ${form.designation == o ? 'selected' : ''}>${o}</option>
            </c:forEach>
          </select>
        </label>
        <label>Category
          <select name="category" required>
            <option ${form.category == 'GIA' ? 'selected' : ''}>GIA</option>
            <option ${form.category == 'SFI' ? 'selected' : ''}>SFI</option>
          </select>
        </label>
        <label>Appointment
          <select name="type" required>
            <option ${form.type == 'Permanent' ? 'selected' : ''}>Permanent</option>
            <option ${form.type == 'Visiting' ? 'selected' : ''}>Visiting</option>
          </select>
        </label>
      </div>
      <div class="row">
        <label>Birth date <input type="date" name="birthDate" required value="${fn:escapeXml(form.birthDate)}"></label>
        <label>Joining date <input type="date" name="joinDate" required value="${fn:escapeXml(form.joinDate)}"></label>
      </div>
      <div class="actions-bar">
        <button class="btn btn-primary" type="submit">Add</button>
        <a class="btn" href="${pageContext.request.contextPath}/hod/staff">Cancel</a>
      </div>
    </form>
  </div>
</t:page>
