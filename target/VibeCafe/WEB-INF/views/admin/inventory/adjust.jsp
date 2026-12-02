<%-- 
    Document   : adjust
    Created on : Nov 30, 2026, 2:07:36 PM
    Author     : Admin
--%>


<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Điều chỉnh kho | Vibe Café</title>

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
                    <h1>Điều chỉnh kho</h1>
                    <p>Điều chỉnh số lượng tồn kho theo kết quả kiểm kê.</p>
                </div>

                <a href="${pageContext.request.contextPath}/admin/inventory"
                   class="inventory-btn inventory-btn-secondary">
                    ← Quay lại
                </a>
            </div>

            <div class="inventory-form-panel">

                <form method="post"
                      action="${pageContext.request.contextPath}/admin/inventory">

                    <input type="hidden"
                           name="action"
                           value="adjust">

                    <div class="inventory-form-group">

                        <label>Biến thể sản phẩm <span>*</span></label>

                        <select name="variantId"
                                required>

                            <option value="">-- Chọn biến thể --</option>

                            <c:forEach var="item"
                                       items="${inventoryList}">

                                <option value="${item.variantId}">
                                    ${item.productName}
                                    - ${item.variantName}
                                    (${item.sku})
                                    - Tồn: ${item.quantity}
                                </option>

                            </c:forEach>

                        </select>

                    </div>

                    <div class="inventory-form-group">

                        <label>Loại điều chỉnh <span>*</span></label>

                        <select name="direction"
                                required>

                            <option value="">-- Chọn --</option>
                            <option value="IN">Điều chỉnh tăng</option>
                            <option value="OUT">Điều chỉnh giảm</option>

                        </select>

                    </div>

                    <div class="inventory-form-group">

                        <label>Số lượng điều chỉnh <span>*</span></label>

                        <input type="number"
                               name="quantity"
                               min="1"
                               required
                               placeholder="Nhập số lượng chênh lệch">
                    </div>

                    <div class="inventory-form-group">

                        <label>Lý do điều chỉnh <span>*</span></label>

                        <textarea name="note"
                                  rows="4"
                                  maxlength="500"
                                  required
                                  placeholder="Ví dụ: Kiểm kê thực tế, hàng lỗi, sai lệch..."></textarea>

                    </div>

                    <div class="inventory-form-actions">

                        <button type="submit"
                                class="inventory-btn inventory-btn-primary">
                            Xác nhận điều chỉnh
                        </button>

                        <a href="${pageContext.request.contextPath}/admin/inventory"
                           class="inventory-btn inventory-btn-secondary">
                            Hủy
                        </a>

                    </div>

                </form>

            </div>

        </div>

        <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

    </body>
</html>

