<%-- 
    Document   : history
    Created on : Nov 30, 2026, 2:07:57 PM
    Author     : Admin
--%>


<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Lịch sử kho | Vibe Café</title>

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
                    <h1>Lịch sử kho hàng</h1>
                    <p>Theo dõi các giao dịch kho hàng đã thực hiện.</p>
                </div>

                <a href="${pageContext.request.contextPath}/admin/inventory"
                   class="inventory-btn inventory-btn-secondary">
                    ← Quay lại kho
                </a>

            </div>

            <div class="inventory-stats">

                <div class="inventory-stat-card">
                    <div class="stat-icon coffee">↻</div>
                    <div>
                        <span class="stat-label">Giao dịch hôm nay</span>
                        <h2>${todayCount}</h2>
                    </div>
                </div>

                <div class="inventory-stat-card">
                    <div class="stat-icon stock">▤</div>
                    <div>
                        <span class="stat-label">Tổng giao dịch</span>
                        <h2>${totalItems}</h2>
                    </div>
                </div>

            </div>

            <div class="inventory-panel">

                <form method="get"
                      action="${pageContext.request.contextPath}/admin/inventory"
                      class="inventory-filter">

                    <input type="hidden"
                           name="action"
                           value="history">

                    <select name="type">

                        <option value="">Tất cả giao dịch</option>

                        <option value="IMPORT"
                                ${type == 'IMPORT' ? 'selected' : ''}>
                            Nhập kho
                        </option>

                        <option value="EXPORT"
                                ${type == 'EXPORT' ? 'selected' : ''}>
                            Xuất kho
                        </option>

                        <option value="ADJUSTMENT"
                                ${type == 'ADJUSTMENT' ? 'selected' : ''}>
                            Điều chỉnh
                        </option>

                    </select>

                    <button type="submit"
                            class="inventory-btn inventory-btn-primary">
                        Lọc
                    </button>

                </form>

                <div class="inventory-table-wrapper">

                    <table class="inventory-table">

                        <thead>
                            <tr>
                                <th>Mã</th>
                                <th>Sản phẩm</th>
                                <th>SKU</th>
                                <th>Loại giao dịch</th>
                                <th>Số lượng</th>
                                <th>Tham chiếu</th>
                                <th>Ghi chú</th>
                                <th>Người thực hiện</th>
                                <th>Thời gian</th>
                            </tr>
                        </thead>

                        <tbody>

                        <c:choose>

                            <c:when test="${not empty transactionList}">

                                <c:forEach var="t"
                                           items="${transactionList}">

                                    <tr>

                                        <td>#${t.id}</td>

                                        <td class="product-name">
                                            ${t.productName}
                                            <div class="variant-subtext">
                                                ${t.variantName}
                                            </div>
                                        </td>

                                        <td>
                                    <c:out value="${t.sku}"/>
                                    </td>

                                    <td>

                                    <c:choose>

                                        <c:when test="${t.transactionType == 'IMPORT'}">
                                            <span class="stock-badge normal">
                                                Nhập kho
                                            </span>
                                        </c:when>

                                        <c:when test="${t.transactionType == 'EXPORT'}">
                                            <span class="stock-badge out">
                                                Xuất kho
                                            </span>
                                        </c:when>

                                        <c:otherwise>
                                            <span class="stock-badge low">
                                                Điều chỉnh
                                            </span>

                                            <div class="variant-subtext">
                                                <c:out value="${t.referenceCode}"/>
                                            </div>
                                        </c:otherwise>

                                    </c:choose>

                                    </td>

                                    <td>

                                    <c:choose>

                                        <c:when test="${t.transactionType == 'EXPORT' || t.referenceCode == 'ADJUSTMENT_OUT'}">

                                            <span class="quantity-negative">
                                                -${t.quantity}
                                            </span>

                                        </c:when>

                                        <c:otherwise>

                                            <span class="quantity-positive">
                                                +${t.quantity}
                                            </span>

                                        </c:otherwise>

                                    </c:choose>

                                    </td>

                                    <td>
                                    <c:out value="${t.referenceCode}"/>
                                    </td>

                                    <td class="note-cell">
                                    <c:out value="${t.note}"/>
                                    </td>

                                    <td>
                                    <c:out value="${t.createdByName}"/>
                                    </td>

                                    <td>
                                        ${t.createdAt}
                                    </td>

                                    </tr>

                                </c:forEach>

                            </c:when>

                            <c:otherwise>

                                <tr>
                                    <td colspan="9"
                                        class="empty-table">
                                        Chưa có giao dịch kho.
                                    </td>
                                </tr>

                            </c:otherwise>

                        </c:choose>

                        </tbody>

                    </table>

                </div>

                <div class="inventory-pagination">

                    <span>${totalItems} giao dịch</span>

                    <div class="pagination-links">

                        <c:if test="${page > 1}">

                            <a href="${pageContext.request.contextPath}/admin/inventory?action=history&page=${page - 1}&type=${type}"
                               class="pagination-btn">
                                ‹ Trước
                            </a>

                        </c:if>

                        <span class="pagination-current">
                            ${page} / ${totalPages}
                        </span>

                        <c:if test="${page < totalPages}">

                            <a href="${pageContext.request.contextPath}/admin/inventory?action=history&page=${page + 1}&type=${type}"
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
