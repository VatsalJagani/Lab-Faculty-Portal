<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="value" required="true" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<span class="badge badge-${fn:toLowerCase(fn:escapeXml(value))}">${fn:escapeXml(value)}</span>
