<%-- 
    Document   : form
    Created on : Nov 30, 2026, 10:29:00 AM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">

        <title>Thêm sản phẩm | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/product-admin.css">
    </head>

    <body>

        <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />

        <div class="admin-main">

            <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

            <main class="product-page">

                <div class="product-header">
                    <div>
                        <h1>
                            <c:choose>
                                <c:when test="${product != null}">
                                    Chỉnh sửa sản phẩm
                                </c:when>
                                <c:otherwise>
                                    Thêm sản phẩm
                                </c:otherwise>
                            </c:choose>
                        </h1>

                        <p>Thông tin sản phẩm Vibe Café</p>
                    </div>
                </div>

                <div class="product-form-card">

                    <form method="post"
                          action="${pageContext.request.contextPath}/admin/products"
                          enctype="multipart/form-data">

                        <c:choose>
                            <c:when test="${product != null}">
                                <input type="hidden"
                                       name="action"
                                       value="update">

                                <input type="hidden"
                                       name="id"
                                       value="${product.id}">
                            </c:when>
                            <c:otherwise>
                                <input type="hidden"
                                       name="action"
                                       value="insert">
                            </c:otherwise>
                        </c:choose>

                        <input type="hidden"
                               name="oldImage"
                               value="<c:out value='${product.imageUrl}'/>">

                        <div class="form-group">

                            <label>Tên sản phẩm *</label>

                            <input type="text"
                                   name="name"
                                   maxlength="200"
                                   required
                                   value="<c:out value='${product.name}'/>"
                                   placeholder="Nhập tên sản phẩm">
                        </div>

                        <div class="form-row">

                            <div class="form-group">
                                <label>Danh mục *</label>

                                <select name="categoryId" required>
                                    <option value="">-- Chọn danh mục --</option>

                                    <c:forEach items="${categories}" var="c">
                                        <option value="${c.id}"
                                                <c:if test="${product != null && product.categoryId == c.id}">
                                                    selected
                                                </c:if>>
                                            <c:out value="${c.name}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                            <div class="form-group">
                                <label>Thương hiệu</label>

                                <select name="brandId">
                                    <option value="">-- Không chọn --</option>

                                    <c:forEach items="${brands}" var="b">
                                        <option value="${b.id}"
                                                <c:if test="${product != null && product.brandId != null && product.brandId == b.id}">
                                                    selected
                                                </c:if>>
                                            <c:out value="${b.name}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                        </div>

                        <div class="form-group">
                            <label>Giá cơ bản (VNĐ) *</label>

                            <input type="number"
                                   name="basePrice"
                                   min="0"
                                   step="1"
                                   required
                                   value="${product != null ? product.basePrice : 0}">
                        </div>

                        <div class="form-group">
                            <label>Mô tả sản phẩm</label>

                            <textarea name="description"
                                      rows="6"
                                      placeholder="Mô tả sản phẩm..."><c:out value="${product.description}"/></textarea>
                        </div>

                        <div class="form-group">
                            <label>Ảnh sản phẩm</label>

                            <input type="file"
                                   name="image"
                                   accept="image/png,image/jpeg,image/webp">

                            <c:if test="${not empty product.imageUrl}">
                                <div class="current-image">
                                    <p>Ảnh hiện tại:</p>

                                    <img src="${pageContext.request.contextPath}/${product.imageUrl}"
                                         alt="Ảnh sản phẩm">
                                </div>
                            </c:if>
                        </div>

                        <div class="form-group">
                            <label>Trạng thái *</label>

                            <select name="status">
                                <option value="1"
                                        <c:if test="${product == null || product.status}">
                                            selected
                                        </c:if>>
                                    Đang kinh doanh
                                </option>

                                <option value="0"
                                        <c:if test="${product != null && !product.status}">
                                            selected
                                        </c:if>>
                                    Ngừng kinh doanh
                                </option>
                            </select>
                        </div>


                        <div class="product-form-actions">

                            <button type="submit" class="btn-save">
                                Lưu sản phẩm
                            </button>

                            <a href="${pageContext.request.contextPath}/admin/products"
                               class="btn-back">
                                Quay lại
                            </a>

                            <c:if test="${not empty product && product.id > 0}">

                                <a href="${pageContext.request.contextPath}/admin/product-images?productId=${product.id}"
                                   class="btn-manage-images">
                                    &#128247; Quản lý ảnh
                                </a>

                            </c:if>

                        </div>


                    </form>

                </div>

            </main>

            <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

        </div>

    </body>
</html>