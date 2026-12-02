<%-- 
    Document   : list
    Created on : Nov 30, 2026, 2:06:44 PM
    Author     : Admin
--%>


<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Quản lý kho | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/inventory.css">
    </head>
    <body>

        <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />
        <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

        <div class="inventory-page">

            <div class="inventory-header">
                <div>
                    <h1>Quản lý kho hàng</h1>
                    <p>Quản lý số lượng tồn kho và tình trạng sản phẩm.</p>
                </div>

                <div class="inventory-header-actions">
                    <a href="${pageContext.request.contextPath}/admin/inventory?action=import"
                       class="inventory-btn inventory-btn-primary">
                        + Nhập kho
                    </a>

                    <a href="${pageContext.request.contextPath}/admin/inventory?action=adjust"
                       class="inventory-btn inventory-btn-secondary">
                        Điều chỉnh kho
                    </a>

                    <a href="${pageContext.request.contextPath}/admin/inventory?action=history"
                       class="inventory-btn inventory-btn-secondary">
                        Lịch sử kho
                    </a>
                </div>
            </div>

            <c:if test="${param.message == 'importSuccess'}">
                <div class="inventory-alert success">
                    Nhập kho thành công!
                </div>
            </c:if>

            <c:if test="${param.message == 'adjustSuccess'}">
                <div class="inventory-alert success">
                    Điều chỉnh kho thành công!
                </div>
            </c:if>

            <c:if test="${param.message == 'minStockSuccess'}">
                <div class="inventory-alert success">
                    Cập nhật ngưỡng tồn thành công!
                </div>
            </c:if>

            <c:if test="${param.message == 'error'}">
                <div class="inventory-alert error">
                    Thao tác thất bại. Vui lòng kiểm tra dữ liệu.
                </div>
            </c:if>

            <!-- STATISTICS -->

            <div class="inventory-stats">

                <div class="inventory-stat-card">
                    <div class="stat-icon coffee">▦</div>
                    <div>
                        <span class="stat-label">Biến thể trong kho</span>
                        <h2>${totalVariants}</h2>
                    </div>
                </div>

                <div class="inventory-stat-card">
                    <div class="stat-icon stock">▤</div>
                    <div>
                        <span class="stat-label">Tổng số lượng tồn</span>
                        <h2>${totalQuantity}</h2>
                    </div>
                </div>

                <div class="inventory-stat-card">
                    <div class="stat-icon warning">!</div>
                    <div>
                        <span class="stat-label">Sắp hết hàng</span>
                        <h2>${lowStockCount}</h2>
                    </div>
                </div>

                <div class="inventory-stat-card">
                    <div class="stat-icon danger">×</div>
                    <div>
                        <span class="stat-label">Hết hàng</span>
                        <h2>${outStockCount}</h2>
                    </div>
                </div>

            </div>

            <!-- SEARCH -->

            <div class="inventory-panel">

                <form method="get"
                      action="${pageContext.request.contextPath}/admin/inventory"
                      class="inventory-filter">

                    <input type="hidden" name="action" value="list">

                    <div class="filter-search">
                        <input type="text"
                               name="keyword"
                               value="${keyword}"
                               placeholder="Tìm sản phẩm, biến thể hoặc SKU...">
                    </div>

                    <div class="filter-select">
                        <select name="status">
                            <option value="">Tất cả trạng thái</option>
                            <option value="NORMAL"
                                    ${status == 'NORMAL' ? 'selected' : ''}>
                                Đủ hàng
                            </option>
                            <option value="LOW"
                                    ${status == 'LOW' ? 'selected' : ''}>
                                Sắp hết
                            </option>
                            <option value="OUT"
                                    ${status == 'OUT' ? 'selected' : ''}>
                                Hết hàng
                            </option>
                        </select>
                    </div>

                    <button type="submit"
                            class="inventory-btn inventory-btn-primary">
                        Tìm kiếm
                    </button>

                    <a href="${pageContext.request.contextPath}/admin/inventory"
                       class="inventory-btn inventory-btn-secondary">
                        Làm mới
                    </a>

                </form>

                <!-- TABLE -->

                <div class="inventory-table-wrapper">

                    <table class="inventory-table">

                        <thead>
                            <tr>
                                <th>Ảnh</th>
                                <th>Sản phẩm</th>
                                <th>SKU</th>
                                <th>Biến thể</th>
                                <th>Tồn kho</th>
                                <th>Ngưỡng</th>
                                <th>Trạng thái</th>
                                <th>Cập nhật</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>

                        <tbody>

                            <c:choose>

                                <c:when test="${not empty inventoryList}">

                                    <c:forEach var="item"
                                               items="${inventoryList}">

                                        <tr>

                                            <td>
                                                <img class="inventory-product-image"
                                                     src="${pageContext.request.contextPath}/${item.imageUrl}"
                                                     alt="${item.productName}"
                                                     onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/products/no-image.png';">
                                            </td>

                                            <td class="product-name">
                                                ${item.productName}
                                            </td>

                                            <td>
                                                <span class="sku-text">
                                                    <c:out value="${item.sku}"/>
                                                </span>
                                            </td>

                                            <td>
                                                ${item.variantName}
                                            </td>

                                            <td>
                                                <span class="quantity-value">
                                                    ${item.quantity}
                                                </span>
                                            </td>

                                            <td>
                                                ${item.minStock}
                                            </td>

                                            <td>
                                                <c:choose>

                                                    <c:when test="${item.stockStatus == 'OUT'}">
                                                        <span class="stock-badge out">
                                                            Hết hàng
                                                        </span>
                                                    </c:when>

                                                    <c:when test="${item.stockStatus == 'LOW'}">
                                                        <span class="stock-badge low">
                                                            Sắp hết
                                                        </span>
                                                    </c:when>

                                                    <c:otherwise>
                                                        <span class="stock-badge normal">
                                                            Đủ hàng
                                                        </span>
                                                    </c:otherwise>

                                                </c:choose>
                                            </td>

                                            <td>
                                                <c:if test="${not empty item.updatedAt}">
                                                    ${item.updatedAt}
                                                </c:if>
                                            </td>

                                            <td>

                                                <div class="inventory-actions">

                                                    <a href="${pageContext.request.contextPath}/admin/inventory?action=import"
                                                       class="action-link import-link">
                                                        Nhập
                                                    </a>

                                                    <a href="${pageContext.request.contextPath}/admin/inventory?action=adjust"
                                                       class="action-link adjust-link">
                                                        Điều chỉnh
                                                    </a>

                                                </div>

                                                <form method="post"
                                                      action="${pageContext.request.contextPath}/admin/inventory"
                                                      class="min-stock-form">

                                                    <input type="hidden"
                                                           name="action"
                                                           value="minStock">

                                                    <input type="hidden"
                                                           name="variantId"
                                                           value="${item.variantId}">

                                                    <input type="number"
                                                           name="minStock"
                                                           min="0"
                                                           value="${item.minStock}"
                                                           class="min-stock-input"
                                                           required>

                                                    <button type="submit"
                                                            class="min-stock-btn">
                                                        Lưu ngưỡng
                                                    </button>

                                                </form>

                                            </td>

                                        </tr>

                                    </c:forEach>

                                </c:when>

                                <c:otherwise>

                                    <tr>
                                        <td colspan="9"
                                            class="empty-table">

                                            Không tìm thấy dữ liệu kho hàng.

                                        </td>
                                    </tr>

                                </c:otherwise>

                            </c:choose>

                        </tbody>

                    </table>

                </div>

                <!-- PAGINATION -->

                <div class="inventory-pagination">

                    <span>
                        ${totalItems} biến thể
                    </span>

                    <div class="pagination-links">

                        <c:if test="${page > 1}">

                            <a href="${pageContext.request.contextPath}/admin/inventory?page=${page - 1}&keyword=${keyword}&status=${status}"
                               class="pagination-btn">
                                ‹ Trước
                            </a>

                        </c:if>

                        <span class="pagination-current">
                            ${page} / ${totalPages}
                        </span>

                        <c:if test="${page < totalPages}">

                            <a href="${pageContext.request.contextPath}/admin/inventory?page=${page + 1}&keyword=${keyword}&status=${status}"
                               class="pagination-btn">
                                Sau ›
                            </a>

                        </c:if>

                    </div>

                </div>

            </div>

        </div>

        <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

    </body>
</html>
