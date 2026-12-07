<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="tab" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<nav class="tabs no-print" aria-label="Coordinator">
  <a href="${base}/coordinator/window" ${tab == 'window' ? 'aria-current="page"' : ''}>Open or close</a>
  <a href="${base}/coordinator/offered" ${tab == 'offered' ? 'aria-current="page"' : ''}>Offered subjects</a>
  <a href="${base}/coordinator/report" ${tab == 'report' ? 'aria-current="page"' : ''}>Who picked what</a>
  <a href="${base}/coordinator/close-term" ${tab == 'close' ? 'aria-current="page"' : ''}>End of term</a>
</nav>
