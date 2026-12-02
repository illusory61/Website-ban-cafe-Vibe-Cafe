<%-- 
    Document   : list
    Created on : Nov 30, 2026, 6:35:22 PM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>

        <meta charset="UTF-8">

        <title>Nhật ký hoạt động | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/system-admin.css">

    </head>

    <body>

        <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />

        <div class="admin-main">

            <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

            <div class="system-page">

                <div class="system-header">
                    <h1>Nhật ký hoạt động</h1>
                    <p>Theo dõi các thao tác trong hệ thống Admin.</p>
                </div>

                <div class="system-card">

                    <form method="get"
                          action="${pageContext.request.contextPath}/admin/activity-logs">

                        <div class="system-filter">

                            <input type="text"
                                   name="keyword"
                                   value="<c:out value='${keyword}'/>"
                                   placeholder="Tìm người dùng">

                            <select name="module">

                                <option value="">Tất cả module</option>

                                <c:forEach var="m" items="${modules}">

                                    <option value="<c:out value='${m}'/>"
                                            ${module == m ? 'selected' : ''}>
                                    <c:out value="${m}"/>
                                    </option>

                                </c:forEach>

                            </select>

                            <button type="submit"
                                    class="system-save-btn">
                                Tìm kiếm
                            </button>

                            <a href="${pageContext.request.contextPath}/admin/activity-logs"
                               class="system-reset-btn">
                                Xóa bộ lọc
                            </a>

                        </div>

                    </form>

                    <div class="system-table-wrap">

                        <table class="system-table">

                            <thead>

                                <tr>
                                    <th>ID</th>
                                    <th>Người dùng</th>
                                    <th>Hành động</th>
                                    <th>Module</th>
                                    <th>Mô tả</th>
                                    <th>IP</th>
                                    <th>Thời gian</th>
                                </tr>

                            </thead>

                            <tbody>

                            <c:forEach var="log" items="${logs}">

                                <tr>

                                    <td>${log.id}</td>

                                    <td>
                                <c:out value="${log.username}"/>
                                </td>

                                <td>
                                    <span class="system-action-tag">
                                        <c:out value="${log.action}"/>
                                    </span>
                                </td>

                                <td>
                                <c:out value="${log.moduleName}"/>
                                </td>

                                <td>
                                <c:out value="${log.description}"/>
                                </td>

                                <td>
                                <c:out value="${log.ipAddress}"/>
                                </td>

                                <td>
                                <fmt:formatDate
                                    value="${log.createdAt}"
                                    pattern="dd/MM/yyyy HH:mm:ss"/>
                                </td>

                                </tr>

                            </c:forEach>

                            <c:if test="${empty logs}">

                                <tr>
                                    <td colspan="7"
                                        class="system-empty">
                                        Chưa có nhật ký hoạt động.
                                    </td>
                                </tr>

                            </c:if>

                            </tbody>

                        </table>

                    </div>

                    <!-- PAGINATION -->

                    <div class="system-pagination">

                        <c:if test="${page > 1}">

                            <a href="?page=${page - 1}&keyword=<c:out value='${keyword}'/>&module=<c:out value='${module}'/>">
                                Trang trước
                            </a>

                        </c:if>

                        <span>
                            Trang ${page} / ${totalPages}
                        </span>

                        <c:if test="${page < totalPages}">

                            <a href="?page=${page + 1}&keyword=<c:out value='${keyword}'/>&module=<c:out value='${module}'/>">
                                Trang sau
                            </a>

                        </c:if>

                    </div>

                </div>

            </div>

            <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

        </div>

    </body>
</html>