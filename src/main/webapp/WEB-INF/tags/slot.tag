<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="slot" type="java.lang.Object" %>
<%@ attribute name="colleagues" required="true" type="java.util.List" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<div class="slot">
  <label>Date <input type="date" name="slotDate" value="${fn:escapeXml(slot.date)}"></label>
  <label>Time <input type="time" name="slotTime" value="${fn:escapeXml(slot.time)}"></label>
  <label>Semester
    <select name="slotSemester">
      <c:forEach var="n" begin="1" end="12">
        <option value="${n}" ${slot.semester == n.toString() ? 'selected' : ''}>${n > 8 ? 'M.Tech. ' : 'B.Tech. '}${n > 8 ? n - 8 : n}</option>
      </c:forEach>
    </select>
  </label>
  <label>Division or batch <input name="slotDivision" maxlength="5" value="${fn:escapeXml(slot.division)}"></label>
  <label>Room <input type="number" name="slotRoom" min="0" max="99999" value="${fn:escapeXml(slot.room)}"></label>
  <label>Subject <input name="slotSubject" list="subject-names" maxlength="50" value="${fn:escapeXml(slot.subject)}"></label>
  <label>Who takes it
    <select name="slotFaculty">
      <option value="">Pick a colleague</option>
      <c:forEach var="p" items="${colleagues}">
        <option value="${p.id}" ${slot.faculty == p.id.toString() ? 'selected' : ''}><c:out value="${p.name}"/> (<c:out value="${p.initials}"/>)</option>
      </c:forEach>
    </select>
  </label>
  <button class="btn btn-small btn-danger" type="button" data-remove-slot>Remove</button>
</div>
