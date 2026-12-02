package com.vibecafe.controller.admin;

import com.vibecafe.dao.BrandDAO;
import com.vibecafe.model.Brand;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/brands")
public class BrandServlet extends HttpServlet {

    private final BrandDAO dao = new BrandDAO();

    private void redirectList(
            HttpServletRequest request,
            HttpServletResponse response,
            String message
    ) throws IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/admin/brands?message="
                + java.net.URLEncoder.encode(
                        message,
                        java.nio.charset.StandardCharsets.UTF_8
                )
        );
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("form".equals(action)) {

            String idParam = request.getParameter("id");

            if (idParam != null) {

                try {

                    int id = Integer.parseInt(idParam);
                    Brand brand = dao.getById(id);

                    if (brand == null) {
                        response.sendError(404);
                        return;
                    }

                    request.setAttribute("brand", brand);

                } catch (NumberFormatException e) {
                    response.sendError(400);
                    return;
                }
            }

            request.setAttribute("pageTitle", "Thương hiệu");

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/brands/form.jsp"
            ).forward(request, response);

            return;
        }

        String keyword = request.getParameter("keyword");

        if (keyword == null) {
            keyword = "";
        }

        int page = 1;
        int pageSize = 10;

        try {

            page = Integer.parseInt(
                    request.getParameter("page") == null
                    ? "1"
                    : request.getParameter("page")
            );

            if (page < 1) {
                page = 1;
            }

        } catch (NumberFormatException e) {
            page = 1;
        }

        int total = dao.count(keyword);

        int totalPages = Math.max(
                1,
                (int) Math.ceil((double) total / pageSize)
        );

        if (page > totalPages) {
            page = totalPages;
        }

        List<Brand> brands
                = dao.getPage(keyword, page, pageSize);

        request.setAttribute("brands", brands);
        request.setAttribute("keyword", keyword);
        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("total", total);
        request.setAttribute("pageTitle", "Thương hiệu");

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/brands/list.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if ("insert".equals(action)) {

            String name = request.getParameter("name");
            String description = request.getParameter("description");
            String statusParam = request.getParameter("status");

            if (name == null || name.trim().isEmpty()) {
                redirectList(request, response, "Tên thương hiệu không được trống.");
                return;
            }

            name = name.trim();

            if (name.length() > 150) {
                redirectList(request, response, "Tên thương hiệu tối đa 150 ký tự.");
                return;
            }

            if (dao.existsByName(name, 0)) {
                redirectList(request, response, "Thương hiệu đã tồn tại.");
                return;
            }

            Brand b = new Brand();

            b.setName(name);
            b.setDescription(description);
            b.setStatus("1".equals(statusParam));

            if (dao.insert(b)) {
                redirectList(request, response, "Thêm thương hiệu thành công.");
            } else {
                redirectList(request, response, "Không thể thêm thương hiệu.");
            }

            return;
        }

        if ("update".equals(action)) {

            try {

                int id = Integer.parseInt(
                        request.getParameter("id")
                );

                String name = request.getParameter("name");
                String description = request.getParameter("description");
                String statusParam = request.getParameter("status");

                if (name == null || name.trim().isEmpty()) {
                    redirectList(request, response, "Tên thương hiệu không được trống.");
                    return;
                }

                name = name.trim();

                if (name.length() > 150) {
                    redirectList(request, response, "Tên thương hiệu tối đa 150 ký tự.");
                    return;
                }

                if (dao.getById(id) == null) {
                    redirectList(request, response, "Thương hiệu không tồn tại.");
                    return;
                }

                if (dao.existsByName(name, id)) {
                    redirectList(request, response, "Tên thương hiệu đã tồn tại.");
                    return;
                }

                Brand b = new Brand();

                b.setId(id);
                b.setName(name);
                b.setDescription(description);
                b.setStatus("1".equals(statusParam));

                if (dao.update(b)) {
                    redirectList(request, response, "Cập nhật thành công.");
                } else {
                    redirectList(request, response, "Cập nhật thất bại.");
                }

            } catch (NumberFormatException e) {
                redirectList(request, response, "ID không hợp lệ.");
            }

            return;
        }

        if ("delete".equals(action)) {

            try {

                int id = Integer.parseInt(
                        request.getParameter("id")
                );

                if (dao.hasProducts(id)) {
                    redirectList(
                            request,
                            response,
                            "Thương hiệu đang được sản phẩm sử dụng."
                    );
                    return;
                }

                if (dao.delete(id)) {
                    redirectList(request, response, "Xóa thành công.");
                } else {
                    redirectList(request, response, "Không thể xóa thương hiệu.");
                }

            } catch (NumberFormatException e) {
                redirectList(request, response, "ID không hợp lệ.");
            }

            return;
        }

        if ("toggle".equals(action)) {

            try {

                int id = Integer.parseInt(
                        request.getParameter("id")
                );

                if (dao.toggleStatus(id)) {
                    redirectList(request, response, "Đổi trạng thái thành công.");
                } else {
                    redirectList(request, response, "Đổi trạng thái thất bại.");
                }

            } catch (NumberFormatException e) {
                redirectList(request, response, "ID không hợp lệ.");
            }

            return;
        }

        redirectList(request, response, "Yêu cầu không hợp lệ.");
    }
}
