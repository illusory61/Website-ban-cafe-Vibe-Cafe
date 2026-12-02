package com.vibecafe.controller.admin;

import com.vibecafe.dao.ProductDAO;
import com.vibecafe.dao.CategoryDAO;
import com.vibecafe.dao.BrandDAO;

import com.vibecafe.model.Product;
import com.vibecafe.model.Category;
import com.vibecafe.model.Brand;

import com.vibecafe.util.UploadUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet("/admin/products")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class ProductServlet extends HttpServlet {

    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private BrandDAO brandDAO;

    @Override
    public void init() {
        productDAO = new ProductDAO();
        categoryDAO = new CategoryDAO();
        brandDAO = new BrandDAO();
    }

    private void redirect(
            HttpServletRequest request,
            HttpServletResponse response,
            String message) throws IOException {

        String encoded = URLEncoder.encode(
                message, StandardCharsets.UTF_8
        );

        response.sendRedirect(
                request.getContextPath()
                + "/admin/products?message=" + encoded
        );
    }

    private void loadFormData(HttpServletRequest request) {
        List<Category> categories = categoryDAO.getAll();
        List<Brand> brands = brandDAO.getAll();

        request.setAttribute("categories", categories);
        request.setAttribute("brands", brands);
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("form".equals(action)) {

            loadFormData(request);

            String idStr = request.getParameter("id");

            if (idStr != null) {
                try {
                    int id = Integer.parseInt(idStr);
                    Product product = productDAO.getById(id);

                    if (product == null) {
                        redirect(request, response,
                                "Không tìm thấy sản phẩm.");
                        return;
                    }

                    request.setAttribute("product", product);

                } catch (NumberFormatException e) {
                    redirect(request, response,
                            "ID sản phẩm không hợp lệ.");
                    return;
                }
            }

            request.setAttribute("pageTitle",
                    "Quản lý sản phẩm");

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/products/form.jsp"
            ).forward(request, response);

            return;
        }

        // Lọc danh sách
        String keyword = request.getParameter("keyword");

        int categoryId = parseInt(
                request.getParameter("categoryId"), 0
        );

        int brandId = parseInt(
                request.getParameter("brandId"), 0
        );

        int statusFilter = parseInt(
                request.getParameter("status"), -1
        );

        int page = Math.max(
                1, parseInt(request.getParameter("page"), 1)
        );

        int pageSize = 10;

        int total = productDAO.count(
                keyword, categoryId, brandId, statusFilter
        );

        int totalPages = Math.max(
                1, (int) Math.ceil(total / (double) pageSize)
        );

        if (page > totalPages) {
            page = totalPages;
        }

        List<Product> products = productDAO.getPage(
                keyword, categoryId, brandId,
                statusFilter, page, pageSize
        );

        loadFormData(request);

        request.setAttribute("products", products);
        request.setAttribute("keyword", keyword);
        request.setAttribute("categoryId", categoryId);
        request.setAttribute("brandId", brandId);
        request.setAttribute("statusFilter", statusFilter);

        request.setAttribute("page", page);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("total", total);
        request.setAttribute("totalPages", totalPages);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/products/list.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if ("toggle".equals(action)) {
            int id = parseInt(request.getParameter("id"), -1);

            if (id > 0 && productDAO.toggleStatus(id)) {
                redirect(request, response,
                        "Đã cập nhật trạng thái sản phẩm.");
            } else {
                redirect(request, response,
                        "Không thể cập nhật trạng thái.");
            }

            return;
        }

        if ("delete".equals(action)) {
            int id = parseInt(request.getParameter("id"), -1);

            if (id <= 0) {
                redirect(request, response,
                        "ID sản phẩm không hợp lệ.");
                return;
            }

            if (productDAO.hasOrderItems(id)) {
                redirect(request, response,
                        "Sản phẩm đã có đơn hàng, không thể xóa.");
                return;
            }

            if (productDAO.delete(id)) {
                redirect(request, response,
                        "Đã xóa sản phẩm.");
            } else {
                redirect(request, response,
                        "Không thể xóa sản phẩm.");
            }

            return;
        }

        if ("insert".equals(action) || "update".equals(action)) {
            saveProduct(request, response, action);
            return;
        }

        redirect(request, response, "Thao tác không hợp lệ.");
    }

    private void saveProduct(
            HttpServletRequest request,
            HttpServletResponse response,
            String action) throws IOException, ServletException {

        try {
            String name = request.getParameter("name");
            String description = request.getParameter("description");
            String priceStr = request.getParameter("basePrice");
            String categoryStr = request.getParameter("categoryId");
            String brandStr = request.getParameter("brandId");
            String statusStr = request.getParameter("status");

            name = name == null ? "" : name.trim();

            if (name.isEmpty() || name.length() > 200) {
                redirect(request, response,
                        "Tên sản phẩm không hợp lệ.");
                return;
            }

            double price = Double.parseDouble(priceStr);

            if (!Double.isFinite(price) || price < 0) {
                redirect(request, response,
                        "Giá sản phẩm không hợp lệ.");
                return;
            }

            int categoryId = Integer.parseInt(categoryStr);

            Integer brandId = null;

            if (brandStr != null && !brandStr.trim().isEmpty()) {
                brandId = Integer.parseInt(brandStr);
            }

            int statusValue = Integer.parseInt(statusStr);

            if (statusValue != 0 && statusValue != 1) {
                redirect(request, response,
                        "Trạng thái không hợp lệ.");
                return;
            }

            int id = parseInt(request.getParameter("id"), 0);

            if (productDAO.existsByName(name, id)) {
                redirect(request, response,
                        "Tên sản phẩm đã tồn tại.");
                return;
            }

            Product product = new Product();

            product.setId(id);
            product.setName(name);
            product.setCategoryId(categoryId);
            product.setBrandId(brandId);
            product.setDescription(description);
            product.setBasePrice(price);
            product.setStatus(statusValue == 1);

            product.setSlug(generateSlug(name));

            // Giữ ảnh cũ khi sửa mà không upload ảnh mới
            String oldImage = request.getParameter("oldImage");
            product.setImageUrl(oldImage);

            Part imagePart = request.getPart("image");

            if (imagePart != null && imagePart.getSize() > 0) {
                String imagePath = UploadUtil.saveImage(
                        imagePart, getServletContext()
                );

                product.setImageUrl(imagePath);
            }

            boolean success;

            if ("insert".equals(action)) {
                success = productDAO.insert(product);
            } else {
                if (id <= 0 || productDAO.getById(id) == null) {
                    redirect(request, response,
                            "Không tìm thấy sản phẩm.");
                    return;
                }

                success = productDAO.update(product);
            }

            if (success) {
                redirect(request, response,
                        "Đã lưu sản phẩm thành công.");
            } else {
                redirect(request, response,
                        "Không thể lưu sản phẩm.");
            }

        } catch (NumberFormatException e) {
            redirect(request, response,
                    "Dữ liệu số không hợp lệ.");
        } catch (IOException e) {
            redirect(request, response,
                    e.getMessage() != null
                    ? e.getMessage()
                    : "Lỗi upload ảnh.");
        }
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private String generateSlug(String value) {
        String normalized = java.text.Normalizer.normalize(
                value, java.text.Normalizer.Form.NFD
        );

        normalized = normalized.replaceAll("\\p{M}", "");
        normalized = normalized.toLowerCase();
        normalized = normalized.replaceAll("[^a-z0-9]+", "-");
        normalized = normalized.replaceAll("(^-|-$)", "");

        return normalized;
    }
}
