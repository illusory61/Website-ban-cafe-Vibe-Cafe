<%-- 
    Document   : form
    Created on : Nov 30, 2026, 12:32:30 AM
    Author     : Admin
--%>


<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">

    <head>

        <meta charset="UTF-8">

        <meta name="viewport"
              content="width=device-width, initial-scale=1.0">

        <title>Thương hiệu | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin-crud.css">

        <script src="https://unpkg.com/lucide@latest/dist/umd/lucide.min.js"></script>

    </head>

    <body class="admin-body">

        <div class="admin-wrapper">

            <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />

            <div class="sidebar-overlay" id="sidebarOverlay"></div>

            <main class="admin-main">

                <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

                <div class="dashboard-content">

                    <div class="crud-page">

                        <div class="crud-header">

                            <div>

                                <h2>

                                    <c:choose>
                                        <c:when test="${brand != null}">
                                            Chỉnh sửa thương hiệu
                                        </c:when>
                                        <c:otherwise>
                                            Thêm thương hiệu
                                        </c:otherwise>
                                    </c:choose>

                                </h2>

                                <p>Thông tin thương hiệu</p>

                            </div>

                        </div>

                        <div class="crud-form-card">

                            <form method="post"
                                  action="${pageContext.request.contextPath}/admin/brands">

                                <c:choose>

                                    <c:when test="${brand != null}">

                                        <input type="hidden"
                                               name="action"
                                               value="update">

                                        <input type="hidden"
                                               name="id"
                                               value="${brand.id}">

                                    </c:when>

                                    <c:otherwise>

                                        <input type="hidden"
                                               name="action"
                                               value="insert">

                                    </c:otherwise>

                                </c:choose>

                                <div class="crud-form-group">

                                    <label for="name">
                                        Tên thương hiệu
                                        <span class="required">*</span>
                                    </label>

                                    <input type="text"
                                           id="name"
                                           name="name"
                                           maxlength="150"
                                           value="<c:out value='${brand.name}'/>"
                                           placeholder="Nhập tên thương hiệu"
                                           required>

                                    <small>
                                        Tên thương hiệu tối đa 150 ký tự.
                                    </small>

                                </div>

                                <div class="crud-form-group">

                                    <label for="description">
                                        Mô tả
                                    </label>

                                    <textarea id="description"
                                              name="description"
                                              placeholder="Nhập mô tả thương hiệu"><c:out value="${brand.description}"/></textarea>

                                </div>

                                <div class="crud-form-group">

                                    <label for="status">
                                        Trạng thái
                                    </label>

                                    <select id="status"
                                            name="status">

                                        <c:choose>

                                            <c:when test="${brand != null}">

                                                <option value="1"
                                                        ${brand.status ? 'selected' : ''}>
                                                    Hoạt động
                                                </option>

                                                <option value="0"
                                                        ${!brand.status ? 'selected' : ''}>
                                                    Ngừng hoạt động
                                                </option>

                                            </c:when>

                                            <c:otherwise>

                                                <option value="1">
                                                    Hoạt động
                                                </option>

                                                <option value="0">
                                                    Ngừng hoạt động
                                                </option>

                                            </c:otherwise>

                                        </c:choose>

                                    </select>

                                </div>

                                <div class="crud-form-actions">

                                    <a href="${pageContext.request.contextPath}/admin/brands"
                                       class="crud-btn crud-btn-secondary">

                                        <i data-lucide="arrow-left"></i>
                                        Quay lại

                                    </a>

                                    <button type="submit"
                                            class="crud-btn crud-btn-primary">

                                        <i data-lucide="save"></i>

                                        <c:choose>
                                            <c:when test="${brand != null}">
                                                Cập nhật
                                            </c:when>
                                            <c:otherwise>
                                                Lưu thương hiệu
                                            </c:otherwise>
                                        </c:choose>

                                    </button>

                                </div>

                            </form>

                        </div>

                        <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

                    </div>

                </div>

            </main>

        </div>

        <script src="${pageContext.request.contextPath}/assets/js/admin.js"></script>

    </body>
</html>
