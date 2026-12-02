<%-- 
    Document   : list
    Created on : Nov 30, 2026, 6:37:31 PM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">

    <head>

        <meta charset="UTF-8">

        <title>Phân quyền | Vibe Café</title>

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

                    <h1>Phân quyền</h1>

                    <p>
                        Quản lý quyền truy cập các chức năng hệ thống.
                    </p>

                </div>

                <c:if test="${param.success == '1'}">
                    <div class="system-success">
                        Cập nhật quyền thành công.
                    </div>
                </c:if>

                <c:if test="${not empty error}">
                    <div class="system-error">
                        <c:out value="${error}"/>
                    </div>
                </c:if>

                <div class="system-card">

                    <form method="post"
                          action="${pageContext.request.contextPath}/admin/permissions">

                        <input type="hidden"
                               name="roleId"
                               value="${roleId}">

                        <h3>Danh sách quyền – Role ID ${roleId}</h3>

                        <div class="system-table-wrap">

                            <table class="system-table">

                                <thead>

                                    <tr>
                                        <th>Chọn</th>
                                        <th>Module</th>
                                        <th>Mã quyền</th>
                                        <th>Tên quyền</th>
                                        <th>Mô tả</th>
                                    </tr>

                                </thead>

                                <tbody>

                                <c:forEach var="p" items="${permissions}">

                                    <tr>

                                        <td>

                                            <input type="checkbox"
                                                   name="permissionIds"
                                                   value="${p.id}"
                                                   ${p.granted ? 'checked' : ''}>

                                        </td>

                                        <td>
                                    <c:out value="${p.moduleName}"/>
                                    </td>

                                    <td>
                                        <code>
                                            <c:out value="${p.permissionCode}"/>
                                        </code>
                                    </td>

                                    <td>
                                    <c:out value="${p.permissionName}"/>
                                    </td>

                                    <td>
                                    <c:out value="${p.description}"/>
                                    </td>

                                    </tr>

                                </c:forEach>

                                </tbody>

                            </table>

                        </div>

                        <div class="system-form-actions">

                            <button type="submit"
                                    class="system-save-btn">
                                Lưu quyền
                            </button>

                        </div>

                    </form>

                </div>

            </div>

            <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

        </div>

    </body>
</html>