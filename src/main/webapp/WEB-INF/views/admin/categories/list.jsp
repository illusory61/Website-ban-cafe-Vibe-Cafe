<%-- 
    Document   : list
    Created on : Nov 30, 2026, 12:30:56 AM
    Author     : Admin
--%>


<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">

        <title>Quản lý danh mục | Vibe Café</title>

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
                                <h2>Quản lý danh mục</h2>
                                <p>Quản lý các danh mục sản phẩm của Vibe Café</p>
                            </div>

                            <a href="${pageContext.request.contextPath}/admin/categories?action=form"
                               class="crud-btn crud-btn-primary">

                                <i data-lucide="plus"></i>
                                <span>Thêm danh mục</span>

                            </a>

                        </div>

                        <c:if test="${not empty param.message}">
                            <div class="crud-alert">
                                <c:out value="${param.message}"/>
                            </div>
                        </c:if>

                        <div class="crud-toolbar">

                            <form method="get"
                                  action="${pageContext.request.contextPath}/admin/categories"
                                  class="crud-search">

                                <i data-lucide="search"></i>

                                <input type="text"
                                       name="keyword"
                                       value="<c:out value='${keyword}'/>"
                                       placeholder="Tìm danh mục...">

                                <button type="submit"
                                        class="crud-btn crud-btn-primary crud-btn-small">
                                    Tìm
                                </button>

                            </form>

                            <span class="pagination-info">
                                Tổng:
                                <strong>
                                    <c:out value="${total}"/>
                                </strong>
                                danh mục
                            </span>

                        </div>

                        <div class="crud-table-wrapper">

                            <table class="crud-table">

                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Tên danh mục</th>
                                        <th>Mô tả</th>
                                        <th>Trạng thái</th>
                                        <th>Ngày tạo</th>
                                        <th>Thao tác</th>
                                    </tr>
                                </thead>

                                <tbody>

                                    <c:forEach items="${categories}"
                                               var="c">

                                        <tr>

                                            <td>
                                                <c:out value="${c.id}"/>
                                            </td>

                                            <td class="crud-name">
                                                <c:out value="${c.name}"/>
                                            </td>

                                            <td class="crud-description">
                                                <c:out value="${c.description}"/>
                                            </td>

                                            <td>

                                                <c:choose>

                                                    <c:when test="${c.status}">
                                                        <span class="status-badge status-active">
                                                            Hoạt động
                                                        </span>
                                                    </c:when>

                                                    <c:otherwise>
                                                        <span class="status-badge status-inactive">
                                                            Ngừng hoạt động
                                                        </span>
                                                    </c:otherwise>

                                                </c:choose>

                                            </td>

                                            <td>
                                                <c:out value="${c.createdAt}"/>
                                            </td>

                                            <td>

                                                <div class="crud-actions">

                                                    <!-- EDIT -->

                                                    <a href="${pageContext.request.contextPath}/admin/categories?action=form&id=${c.id}"
                                                       class="crud-icon-btn"
                                                       title="Chỉnh sửa">

                                                        <i data-lucide="pencil"></i>

                                                    </a>

                                                    <!-- TOGGLE -->

                                                    <form method="post"
                                                          action="${pageContext.request.contextPath}/admin/categories">

                                                        <input type="hidden"
                                                               name="action"
                                                               value="toggle">

                                                        <input type="hidden"
                                                               name="id"
                                                               value="${c.id}">

                                                        <button type="submit"
                                                                class="crud-icon-btn"
                                                                title="Đổi trạng thái">

                                                            <i data-lucide="power"></i>

                                                        </button>

                                                    </form>

                                                    <!-- DELETE -->

                                                    <form method="post"
                                                          action="${pageContext.request.contextPath}/admin/categories"
                                                          onsubmit="return confirm('Bạn có chắc muốn xóa danh mục này?');">

                                                        <input type="hidden"
                                                               name="action"
                                                               value="delete">

                                                        <input type="hidden"
                                                               name="id"
                                                               value="${c.id}">

                                                        <button type="submit"
                                                                class="crud-icon-btn danger"
                                                                title="Xóa">

                                                            <i data-lucide="trash-2"></i>

                                                        </button>

                                                    </form>

                                                </div>

                                            </td>

                                        </tr>

                                    </c:forEach>

                                    <c:if test="${empty categories}">

                                        <tr>
                                            <td colspan="6">
                                                <div class="crud-empty">
                                                    Không tìm thấy danh mục.
                                                </div>
                                            </td>
                                        </tr>

                                    </c:if>

                                </tbody>

                            </table>

                            <!-- PAGINATION -->

                            <div class="crud-pagination">

                                <div class="pagination-info">
                                    Trang
                                    <strong><c:out value="${page}"/></strong>
                                    /
                                    <strong><c:out value="${totalPages}"/></strong>
                                </div>

                                <div class="pagination-buttons">

                                    <c:if test="${page > 1}">

                                        <a href="${pageContext.request.contextPath}/admin/categories?keyword=${keyword}&page=${page - 1}">
                                            <i data-lucide="chevron-left"></i>
                                        </a>

                                    </c:if>

                                    <c:forEach begin="1"
                                               end="${totalPages}"
                                               var="p">

                                        <a href="${pageContext.request.contextPath}/admin/categories?keyword=${keyword}&page=${p}"
                                           class="${p == page ? 'active' : ''}">

                                            <c:out value="${p}"/>

                                        </a>

                                    </c:forEach>

                                    <c:if test="${page < totalPages}">

                                        <a href="${pageContext.request.contextPath}/admin/categories?keyword=${keyword}&page=${page + 1}">
                                            <i data-lucide="chevron-right"></i>
                                        </a>

                                    </c:if>

                                </div>

                            </div>

                        </div>

                        <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

                    </div>

                </div>

            </main>

        </div>

        <script src="${pageContext.request.contextPath}/assets/js/admin.js"></script>

    </body>
</html>
