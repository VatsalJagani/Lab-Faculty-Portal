<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<t:page title="Home" active="home">
  <div class="page-head">
    <div>
      <h1>Hello, <c:out value="${sessionScope.user.displayName}"/></h1>
      <p class="muted">Here's what needs you.</p>
    </div>
    <a class="btn btn-primary" href="${base}/leave/apply">Apply for leave</a>
  </div>

  <div class="grid">
    <a class="card tile" href="${base}/cover">
      <div class="stat">${coverOpen}</div>
      <div>class${coverOpen == 1 ? '' : 'es'} to cover for colleagues</div>
    </a>
    <a class="card tile" href="${base}/leave">
      <div class="stat">${myOpen}</div>
      <div>of your requests waiting</div>
    </a>
    <c:if test="${sessionScope.user.hod}">
      <a class="card tile" href="${base}/hod/leave">
        <div class="stat">${hodReady}</div>
        <div>request${hodReady == 1 ? '' : 's'} ready for your decision</div>
      </a>
    </c:if>
    <c:if test="${sessionScope.user.teaching}">
      <a class="card tile" href="${base}/subjects">
        <c:choose>
          <c:when test="${not empty openTerm}">
            <div class="stat">Open</div><div>subject preferences for the <c:out value="${fn:toLowerCase(openTerm.label)}"/></div>
          </c:when>
          <c:otherwise><div class="stat">Closed</div><div>subject preferences</div></c:otherwise>
        </c:choose>
      </a>
    </c:if>
  </div>

  <div class="card">
    <h2>Leave left this year</h2>
    <div class="table-wrap">
      <table>
        <thead><tr><th>Type</th><th class="num">Allowed</th><th class="num">Taken</th><th class="num">Left</th></tr></thead>
        <tbody>
        <c:forEach var="b" items="${balances}">
          <tr>
            <td><c:out value="${b.label}"/></td>
            <td class="num">${empty b.allowed ? 'No limit' : b.allowed}</td>
            <td class="num"><fmt:formatNumber value="${b.taken}" maxFractionDigits="1"/></td>
            <td class="num">
              <c:choose><c:when test="${empty b.left}">No limit</c:when>
                <c:otherwise><fmt:formatNumber value="${b.left}" maxFractionDigits="1"/></c:otherwise></c:choose>
            </td>
          </tr>
        </c:forEach>
        </tbody>
      </table>
    </div>
  </div>

  <c:if test="${sessionScope.user.hod}">
    <p class="muted">End of the year? <a href="${base}/hod/year-end">Save this year's leave records and start fresh balances.</a></p>
  </c:if>
</t:page>
