package com.vibecafe.controller.admin;

import com.vibecafe.dao.ProductImageDAO;
import com.vibecafe.model.ProductImage;
import com.vibecafe.util.UploadUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/product-images")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 20 * 1024 * 1024
)
public class ProductImageServlet extends HttpServlet {

    private ProductImageDAO productImageDAO;

    @Override
    public void init() {
        productImageDAO = new ProductImageDAO();
    }

    // =========================================
    // GET: LIST IMAGES BY PRODUCT
    // =========================================
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        int productId = parseInt(request.getParameter("productId"), -1);

        if (productId <= 0) {
            response.sendRedirect(
                    request.getContextPath() + "/admin/products"
            );
            return;
        }

        List<ProductImage> images
                = productImageDAO.getByProductId(productId);

        request.setAttribute("productId", productId);
        request.setAttribute("images", images);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/products/images.jsp"
        ).forward(request, response);
    }

    // =========================================
    // POST: HANDLE ACTIONS
    // =========================================
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        int productId = parseInt(
                request.getParameter("productId"), -1
        );

        if (productId <= 0) {
            response.sendRedirect(
                    request.getContextPath() + "/admin/products"
            );
            return;
        }

        if (action == null) {
            redirectToImages(request, response, productId,
                    "invalidAction");
            return;
        }

        switch (action) {

            case "insert":
                insertImage(request, response, productId);
                break;

            case "setPrimary":
                setPrimaryImage(request, response, productId);
                break;

            case "delete":
                deleteImage(request, response, productId);
                break;

            case "updateSort":
                updateSortOrder(request, response, productId);
                break;

            default:
                redirectToImages(request, response, productId,
                        "invalidAction");
                break;
        }
    }

    // =========================================
    // 1. INSERT IMAGE
    // =========================================
    private void insertImage(
            HttpServletRequest request,
            HttpServletResponse response,
            int productId
    ) throws IOException, ServletException {

        Part filePart = request.getPart("image");

        if (filePart == null || filePart.getSize() <= 0) {
            redirectToImages(request, response, productId,
                    "noFile");
            return;
        }

        // Kiểm tra số lượng ảnh hiện tại
        int currentCount
                = productImageDAO.countByProductId(productId);

        // Upload file
        String imageUrl;

        try {
            imageUrl = UploadUtil.saveImage(
                    filePart, getServletContext()
            );
        } catch (Exception e) {
            redirectToImages(request, response, productId,
                    "uploadError");
            return;
        }

        if (imageUrl == null || imageUrl.isBlank()) {
            redirectToImages(request, response, productId,
                    "uploadError");
            return;
        }

        ProductImage image = new ProductImage();

        image.setProductId(productId);
        image.setImageUrl(imageUrl);

        // Nếu chưa có ảnh thì ảnh đầu tiên là ảnh đại diện
        image.setPrimary(currentCount == 0);

        image.setSortOrder(currentCount);

        boolean success = productImageDAO.insert(image);

        if (success) {
            redirectToImages(request, response, productId,
                    "insertSuccess");
        } else {
            redirectToImages(request, response, productId,
                    "insertError");
        }
    }

    // =========================================
    // 2. SET PRIMARY IMAGE
    // =========================================
    private void setPrimaryImage(
            HttpServletRequest request,
            HttpServletResponse response,
            int productId
    ) throws IOException {

        int imageId = parseInt(
                request.getParameter("imageId"), -1
        );

        if (imageId <= 0) {
            redirectToImages(request, response, productId,
                    "invalidImage");
            return;
        }

        // Kiểm tra ảnh có thuộc sản phẩm hay không
        ProductImage image = productImageDAO.getById(imageId);

        if (image == null || image.getProductId() != productId) {
            redirectToImages(request, response, productId,
                    "invalidImage");
            return;
        }

        boolean success = productImageDAO.setPrimaryImage(
                productId, imageId
        );

        if (success) {
            redirectToImages(request, response, productId,
                    "primarySuccess");
        } else {
            redirectToImages(request, response, productId,
                    "primaryError");
        }
    }

    // =========================================
    // 3. DELETE IMAGE
    // =========================================
    private void deleteImage(
            HttpServletRequest request,
            HttpServletResponse response,
            int productId
    ) throws IOException {

        int imageId = parseInt(
                request.getParameter("imageId"), -1
        );

        if (imageId <= 0) {
            redirectToImages(request, response, productId,
                    "invalidImage");
            return;
        }

        ProductImage image = productImageDAO.getById(imageId);

        // Kiểm tra ảnh thuộc sản phẩm
        if (image == null || image.getProductId() != productId) {
            redirectToImages(request, response, productId,
                    "invalidImage");
            return;
        }

        boolean success = productImageDAO.delete(imageId);

        if (success) {

            // Nếu xóa ảnh đại diện, chọn ảnh còn lại
            if (image.isPrimary()) {

                List<ProductImage> remaining
                        = productImageDAO.getByProductId(productId);

                if (!remaining.isEmpty()) {
                    productImageDAO.setPrimaryImage(
                            productId, remaining.get(0).getId()
                    );
                }
            }

            redirectToImages(request, response, productId,
                    "deleteSuccess");

        } else {
            redirectToImages(request, response, productId,
                    "deleteError");
        }
    }

    // =========================================
    // 4. UPDATE SORT ORDER
    // =========================================
    private void updateSortOrder(
            HttpServletRequest request,
            HttpServletResponse response,
            int productId
    ) throws IOException {

        int imageId = parseInt(
                request.getParameter("imageId"), -1
        );

        int sortOrder = parseInt(
                request.getParameter("sortOrder"), -1
        );

        if (imageId <= 0 || sortOrder < 0) {
            redirectToImages(request, response, productId,
                    "invalidSort");
            return;
        }

        ProductImage image = productImageDAO.getById(imageId);

        if (image == null || image.getProductId() != productId) {
            redirectToImages(request, response, productId,
                    "invalidImage");
            return;
        }

        boolean success = productImageDAO.updateSortOrder(
                imageId, productId, sortOrder
        );

        if (success) {
            redirectToImages(request, response, productId,
                    "sortSuccess");
        } else {
            redirectToImages(request, response, productId,
                    "sortError");
        }
    }

    // =========================================
    // 5. REDIRECT HELPER
    // =========================================
    private void redirectToImages(
            HttpServletRequest request,
            HttpServletResponse response,
            int productId,
            String message
    ) throws IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/admin/product-images?productId="
                + productId
                + "&message="
                + message
        );
    }

    // =========================================
    // 6. PARSE INTEGER
    // =========================================
    private int parseInt(String value, int defaultValue) {

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
