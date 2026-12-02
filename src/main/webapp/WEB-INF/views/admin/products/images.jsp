<%-- 
    Document   : images
    Created on : Nov 30, 2026, 1:07:14 PM
    Author     : Admin
--%>


<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">

        <title>Quản lý hình ảnh | Vibe Café Admin</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/product-images.css">
    </head>

    <body>

        <div class="admin-wrapper">

            <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />

            <main class="admin-main">

                <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

                <section class="image-management">

                    <!-- HEADER -->
                    <div class="image-page-header">

                        <div>
                            <div class="breadcrumb">
                                <a href="${pageContext.request.contextPath}/admin/products">
                                    Sản phẩm
                                </a>
                                <span>/</span>
                                <span>Quản lý hình ảnh</span>
                            </div>

                            <h1>Quản lý hình ảnh</h1>

                            <p class="page-description">
                                Quản lý hình ảnh cho sản phẩm #${productId}
                            </p>
                        </div>

                        <a class="btn-back"
                           href="${pageContext.request.contextPath}/admin/products">
                            <span>&larr;</span>
                            Quay lại sản phẩm
                        </a>

                    </div>

                    <!-- MESSAGE -->
                    <c:if test="${not empty param.message}">

                        <div class="image-alert
                             ${param.message.contains('Error') ||
                               param.message == 'noFile' ||
                               param.message == 'invalidImage' ||
                               param.message == 'invalidSort' ||
                               param.message == 'invalidAction'
                               ? 'alert-error' : 'alert-success'}">

                            <c:choose>

                                <c:when test="${param.message == 'insertSuccess'}">
                                    Thêm hình ảnh thành công.
                                </c:when>

                                <c:when test="${param.message == 'insertError'}">
                                    Không thể thêm hình ảnh vào database.
                                </c:when>

                                <c:when test="${param.message == 'uploadError'}">
                                    Upload thất bại. Hãy kiểm tra định dạng hoặc dung lượng ảnh.
                                </c:when>

                                <c:when test="${param.message == 'noFile'}">
                                    Vui lòng chọn hình ảnh.
                                </c:when>

                                <c:when test="${param.message == 'primarySuccess'}">
                                    Đã cập nhật ảnh đại diện.
                                </c:when>

                                <c:when test="${param.message == 'primaryError'}">
                                    Không thể cập nhật ảnh đại diện.
                                </c:when>

                                <c:when test="${param.message == 'deleteSuccess'}">
                                    Đã xóa hình ảnh.
                                </c:when>

                                <c:when test="${param.message == 'deleteError'}">
                                    Không thể xóa hình ảnh.
                                </c:when>

                                <c:when test="${param.message == 'sortSuccess'}">
                                    Đã cập nhật thứ tự hình ảnh.
                                </c:when>

                                <c:when test="${param.message == 'sortError'}">
                                    Không thể cập nhật thứ tự.
                                </c:when>

                                <c:when test="${param.message == 'invalidImage'}">
                                    Hình ảnh không hợp lệ hoặc không thuộc sản phẩm.
                                </c:when>

                                <c:when test="${param.message == 'invalidSort'}">
                                    Thứ tự hình ảnh không hợp lệ.
                                </c:when>

                                <c:when test="${param.message == 'invalidAction'}">
                                    Thao tác không hợp lệ.
                                </c:when>

                                <c:otherwise>
                                    Thao tác đã được xử lý.
                                </c:otherwise>

                            </c:choose>

                        </div>

                    </c:if>

                    <!-- UPLOAD -->
                    <div class="upload-card">

                        <div class="upload-card-header">

                            <div>
                                <h2>Thêm hình ảnh mới</h2>
                                <p>
                                    Chọn hình ảnh JPG hoặc PNG,
                                    dung lượng tối đa 5MB mỗi ảnh.
                                </p>
                            </div>

                        </div>

                        <form action="${pageContext.request.contextPath}/admin/product-images"
                              method="post"
                              enctype="multipart/form-data"
                              class="upload-form">

                            <input type="hidden"
                                   name="action"
                                   value="insert">

                            <input type="hidden"
                                   name="productId"
                                   value="${productId}">

                            <div class="upload-area">

                                <label for="imageFile" class="upload-label">

                                    <div class="upload-icon">
                                        &#128247;
                                    </div>

                                    <strong>Chọn hình ảnh để tải lên</strong>

                                    <span>
                                        JPG, PNG · tối đa 5MB
                                    </span>

                                </label>

                                <input type="file"
                                       id="imageFile"
                                       name="image"
                                       accept="image/jpeg,image/png"
                                       required>

                                <div class="upload-preview" id="uploadPreview">

                                    <img id="previewImage"
                                         src=""
                                         alt="Ảnh xem trước">

                                    <span id="previewName"></span>

                                </div>

                            </div>

                            <button type="submit" class="btn-upload">
                                <span>&#8679;</span>
                                Tải ảnh lên
                            </button>

                        </form>

                    </div>

                    <!-- IMAGE LIST -->
                    <div class="image-list-card">

                        <div class="image-list-header">

                            <div>
                                <h2>Danh sách hình ảnh</h2>

                                <p>
                                    <c:out value="${images.size()}"/> hình ảnh
                                </p>
                            </div>

                        </div>

                        <c:choose>

                            <c:when test="${not empty images}">

                                <div class="image-grid">

                                    <c:forEach var="img" items="${images}">

                                        <div class="image-item
                                             ${img.primary ? 'primary-image' : ''}">

                                            <!-- IMAGE -->
                                            <div class="image-preview-container">

                                                <img class="product-image-preview"
                                                     src="${pageContext.request.contextPath}/${img.imageUrl}"
                                                     alt="Hình ảnh sản phẩm"
                                                     loading="lazy">

                                                <c:if test="${img.primary}">

                                                    <div class="primary-badge">
                                                        &#9733; Ảnh đại diện
                                                    </div>

                                                </c:if>

                                            </div>

                                            <!-- INFO -->
                                            <div class="image-info">

                                                <div class="image-meta">

                                                    <span class="image-id">
                                                        ID: ${img.id}
                                                    </span>

                                                    <span class="image-order">
                                                        Thứ tự: ${img.sortOrder}
                                                    </span>

                                                </div>

                                                <!-- UPDATE SORT -->
                                                <form action="${pageContext.request.contextPath}/admin/product-images"
                                                      method="post"
                                                      class="sort-form">

                                                    <input type="hidden"
                                                           name="action"
                                                           value="updateSort">

                                                    <input type="hidden"
                                                           name="productId"
                                                           value="${productId}">

                                                    <input type="hidden"
                                                           name="imageId"
                                                           value="${img.id}">

                                                    <label for="sort-${img.id}">
                                                        Thứ tự hiển thị
                                                    </label>

                                                    <div class="sort-input-group">

                                                        <input type="number"
                                                               id="sort-${img.id}"
                                                               name="sortOrder"
                                                               min="0"
                                                               value="${img.sortOrder}"
                                                               required>

                                                        <button type="submit"
                                                                class="btn-sort">
                                                            Lưu
                                                        </button>

                                                    </div>

                                                </form>

                                                <!-- ACTIONS -->
                                                <div class="image-actions">

                                                    <c:if test="${!img.primary}">

                                                        <form action="${pageContext.request.contextPath}/admin/product-images"
                                                              method="post">

                                                            <input type="hidden"
                                                                   name="action"
                                                                   value="setPrimary">

                                                            <input type="hidden"
                                                                   name="productId"
                                                                   value="${productId}">

                                                            <input type="hidden"
                                                                   name="imageId"
                                                                   value="${img.id}">

                                                            <button type="submit"
                                                                    class="btn-primary-image">
                                                                &#9733; Đặt ảnh chính
                                                            </button>

                                                        </form>

                                                    </c:if>

                                                    <form action="${pageContext.request.contextPath}/admin/product-images"
                                                          method="post"
                                                          onsubmit="return confirm('Bạn có chắc muốn xóa hình ảnh này?');">

                                                        <input type="hidden"
                                                               name="action"
                                                               value="delete">

                                                        <input type="hidden"
                                                               name="productId"
                                                               value="${productId}">

                                                        <input type="hidden"
                                                               name="imageId"
                                                               value="${img.id}">

                                                        <button type="submit"
                                                                class="btn-delete-image">
                                                            &#128465; Xóa ảnh
                                                        </button>

                                                    </form>

                                                </div>

                                            </div>

                                        </div>

                                    </c:forEach>

                                </div>

                            </c:when>

                            <c:otherwise>

                                <div class="empty-images">

                                    <div class="empty-icon">
                                        &#128247;
                                    </div>

                                    <h3>Chưa có hình ảnh</h3>

                                    <p>
                                        Hãy tải hình ảnh đầu tiên cho sản phẩm này.
                                    </p>

                                </div>

                            </c:otherwise>

                        </c:choose>

                    </div>

                </section>

                <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

            </main>

        </div>

        <script src="${pageContext.request.contextPath}/assets/js/admin.js"></script>

        <script>
                                                              const imageFile = document.getElementById("imageFile");
                                                              const uploadPreview = document.getElementById("uploadPreview");
                                                              const previewImage = document.getElementById("previewImage");
                                                              const previewName = document.getElementById("previewName");

                                                              imageFile.addEventListener("change", function () {

                                                                  if (!this.files || this.files.length === 0) {
                                                                      uploadPreview.style.display = "none";
                                                                      return;
                                                                  }

                                                                  const file = this.files[0];

                                                                  previewImage.src = URL.createObjectURL(file);
                                                                  previewName.textContent = file.name;

                                                                  uploadPreview.style.display = "flex";
                                                              });
        </script>

    </body>
</html>
