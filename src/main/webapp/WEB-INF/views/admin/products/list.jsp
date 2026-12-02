<%-- 
    Document   : list
    Created on : Nov 30, 2026, 10:28:04 AM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Quản lý sản phẩm | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/product-admin.css">
        <script src="https://unpkg.com/lucide@latest/dist/umd/lucide.min.js"></script>
    </head>

    <body>

        <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />

        <div class="admin-main">

            <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

            <main class="product-page">

                <div class="product-header">
                    <div>
                        <h1>Quản lý sản phẩm</h1>
                        <p>Quản lý danh sách sản phẩm Vibe Café</p>
                    </div>

                    <a class="product-btn primary"
                       href="${pageContext.request.contextPath}/admin/products?action=form">
                        <i data-lucide="plus"></i>
                        Thêm sản phẩm
                    </a>
                </div>

                <c:if test="${not empty param.message}">
                    <div class="product-alert">
                        <c:out value="${param.message}"/>
                    </div>
                </c:if>

                <form method="get"
                      action="${pageContext.request.contextPath}/admin/products"
                      class="product-filter">

                    <input type="text"
                           name="keyword"
                           placeholder="Tìm tên sản phẩm..."
                           value="<c:out value='${keyword}'/>">

                    <select name="categoryId">
                        <option value="0">Tất cả danh mục</option>

                        <c:forEach items="${categories}" var="c">
                            <option value="${c.id}"
                                    <c:if test="${categoryId == c.id}">
                                        selected
                                    </c:if>>
                                <c:out value="${c.name}"/>
                            </option>
                        </c:forEach>
                    </select>

                    <select name="brandId">
                        <option value="0">Tất cả thương hiệu</option>

                        <c:forEach items="${brands}" var="b">
                            <option value="${b.id}"
                                    <c:if test="${brandId == b.id}">
                                        selected
                                    </c:if>>
                                <c:out value="${b.name}"/>
                            </option>
                        </c:forEach>
                    </select>

                    <select name="status">
                        <option value="-1"
                                <c:if test="${statusFilter == -1}">
                                    selected
                                </c:if>>
                            Tất cả trạng thái
                        </option>

                        <option value="1"
                                <c:if test="${statusFilter == 1}">
                                    selected
                                </c:if>>
                            Đang kinh doanh
                        </option>

                        <option value="0"
                                <c:if test="${statusFilter == 0}">
                                    selected
                                </c:if>>
                            Ngừng kinh doanh
                        </option>
                    </select>

                    <button type="submit" class="product-btn primary">
                        Tìm kiếm
                    </button>

                    <a href="${pageContext.request.contextPath}/admin/products"
                       class="product-btn secondary">
                        Làm mới
                    </a>
                </form>

                <div class="product-table-wrap">
                    <table class="product-table">

                        <thead>
                            <tr>
                                <th>STT</th>
                                <th>Ảnh</th>
                                <th>Tên sản phẩm</th>
                                <th>Danh mục</th>
                                <th>Thương hiệu</th>
                                <th>Giá</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>

                        <tbody>

                            <c:forEach items="${products}" var="p">
                                <tr>

                                    <td>${p.id}</td>

                                    <td class="product-image-cell">
                                        <c:choose>
                                            <c:when test="${not empty p.imageUrl}">
                                                <img src="${pageContext.request.contextPath}/${p.imageUrl}"
                                                     alt="${p.name}"
                                                     class="product-thumbnail">
                                            </c:when>
                                            <c:otherwise>
                                                <img src="${pageContext.request.contextPath}/assets/images/products/no-image.png"
                                                     alt="Chưa có ảnh"
                                                     class="product-thumbnail">
                                            </c:otherwise>
                                        </c:choose>
                                    </td>

                                    <td class="product-name">
                                        <c:out value="${p.name}"/>
                                    </td>

                                    <td>
                                        <c:out value="${p.categoryName}"/>
                                    </td>

                                    <td>
                                        <c:out value="${p.brandName}"/>
                                    </td>

                                    <td class="product-price">
                                        <c:out value="${p.basePrice}"/> đ
                                    </td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${p.status}">
                                                <span class="status active">
                                                    Đang kinh doanh
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="status inactive">
                                                    Ngừng kinh doanh
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>


                                    <td class="product-actions">

                                        <!-- SỬA SẢN PHẨM -->
                                        <a href="${pageContext.request.contextPath}/admin/products?action=form&id=${p.id}"
                                           class="btn-edit">
                                            <i data-lucide="pencil"></i>
                                            Sửa
                                        </a>

                                        <!-- QUẢN LÝ ẢNH -->
                                        <a href="${pageContext.request.contextPath}/admin/product-images?productId=${p.id}"
                                           class="btn-manage-images">
                                            &#128247; Quản lý ảnh
                                        </a>

                                        <!-- BẬT / TẮT TRẠNG THÁI -->
                                        <form action="${pageContext.request.contextPath}/admin/products"
                                              method="post">

                                            <input type="hidden" name="action" value="toggle">

                                            <input type="hidden" name="id" value="${p.id}">

                                            <button type="submit" class="btn-toggle">
                                                ${p.status ? 'Ẩn' : 'Hiện'}
                                            </button>

                                        </form>

                                        <!-- XÓA SẢN PHẨM -->
                                        <form action="${pageContext.request.contextPath}/admin/products"
                                              method="post"
                                              onsubmit="return confirm('Bạn có chắc muốn xóa sản phẩm này?');">

                                            <input type="hidden" name="action" value="delete">

                                            <input type="hidden" name="id" value="${p.id}">

                                            <button type="submit" class="btn-delete">
                                                <i data-lucide="trash-2"></i>
                                                Xóa
                                            </button>

                                        </form>

                                    </td>


                                </tr>
                            </c:forEach>

                            <c:if test="${empty products}">
                                <tr>
                                    <td colspan="8" class="empty">
                                        Không tìm thấy sản phẩm.
                                    </td>
                                </tr>
                            </c:if>

                        </tbody>
                    </table>
                </div>

                <div class="product-pagination">

                    <div>
                        Tổng <strong>${total}</strong> sản phẩm |
                        Trang <strong>${page}</strong>/<strong>${totalPages}</strong>
                    </div>

                    <div class="pagination-buttons">

                        <c:if test="${page > 1}">
                            <a href="${pageContext.request.contextPath}/admin/products?page=${page-1}&keyword=${keyword}&categoryId=${categoryId}&brandId=${brandId}&status=${statusFilter}">
                                Trang trước
                            </a>
                        </c:if>

                        <c:if test="${page < totalPages}">
                            <a href="${pageContext.request.contextPath}/admin/products?page=${page+1}&keyword=${keyword}&categoryId=${categoryId}&brandId=${brandId}&status=${statusFilter}">
                                Trang sau
                            </a>
                        </c:if>

                    </div>
                </div>

            </main>

            <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

        </div>

    </body>
</html>