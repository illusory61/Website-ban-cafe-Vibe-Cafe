package com.vibecafe.controller.admin;

import com.vibecafe.dao.OrderDAO;
import com.vibecafe.model.Order;

import com.vibecafe.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/orders")
public class OrderServlet extends HttpServlet {

    private OrderDAO orderDAO;

    @Override
    public void init() {
        orderDAO = new OrderDAO();
    }

    // =========================
    // GET
    // =========================
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {

            if ("detail".equals(action)) {
                showDetail(request, response);
                return;
            }

            if ("history".equals(action)) {
                showHistory(request, response);
                return;
            }

            showList(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Lỗi truy vấn quản lý đơn hàng", e
            );
        }
    }

    private void showList(
            HttpServletRequest request,
            HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");

        if (keyword == null) {
            keyword = "";
        }

        if (status == null) {
            status = "";
        }

        int page = 1;
        int pageSize = 10;

        try {
            page = Integer.parseInt(
                    request.getParameter("page")
            );
        } catch (Exception ignored) {
        }

        if (page < 1) {
            page = 1;
        }

        int totalOrders = orderDAO.countOrders();

        int pending = orderDAO.countByStatus("PENDING");
        int confirmed = orderDAO.countByStatus("CONFIRMED");
        int processing = orderDAO.countByStatus("PROCESSING");
        int shipping = orderDAO.countByStatus("SHIPPING");
        int completed = orderDAO.countByStatus("COMPLETED");
        int cancelled = orderDAO.countByStatus("CANCELLED");

        double revenue = orderDAO.getRevenue();

        int filteredCount = orderDAO.countFiltered(
                keyword, status
        );

        int totalPages = (int) Math.ceil(
                (double) filteredCount / pageSize
        );

        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }

        request.setAttribute(
                "orders",
                orderDAO.getOrders(
                        keyword, status, page, pageSize
                )
        );

        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);

        request.setAttribute("page", page);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("filteredCount", filteredCount);

        request.setAttribute("totalOrders", totalOrders);
        request.setAttribute("pending", pending);
        request.setAttribute("confirmed", confirmed);
        request.setAttribute("processing", processing);
        request.setAttribute("shipping", shipping);
        request.setAttribute("completed", completed);
        request.setAttribute("cancelled", cancelled);
        request.setAttribute("revenue", revenue);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/orders/list.jsp"
        ).forward(request, response);
    }

    private void showDetail(
            HttpServletRequest request,
            HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int id = getOrderId(request);

        if (id <= 0) {
            response.sendRedirect(
                    request.getContextPath() + "/admin/orders"
            );
            return;
        }

        Order order = orderDAO.getOrderById(id);

        if (order == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/orders?error=notfound"
            );

            return;
        }

        request.setAttribute("order", order);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/orders/detail.jsp"
        ).forward(request, response);
    }

    private void showHistory(
            HttpServletRequest request,
            HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int id = getOrderId(request);

        if (id <= 0) {
            response.sendRedirect(
                    request.getContextPath() + "/admin/orders"
            );
            return;
        }

        Order order = orderDAO.getOrderById(id);

        if (order == null) {

            response.sendRedirect(
                    request.getContextPath() + "/admin/orders"
            );

            return;
        }

        request.setAttribute("order", order);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/orders/history.jsp"
        ).forward(request, response);
    }

    // =========================
    // POST
    // =========================
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if (!"updateStatus".equals(action)) {

            response.sendRedirect(
                    request.getContextPath() + "/admin/orders"
            );

            return;
        }

        try {

            int orderId = getOrderId(request);

            String newStatus = request.getParameter("status");
            String note = request.getParameter("note");

            int adminId = getAdminId(request);

            if (orderId <= 0 || adminId <= 0) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/orders?error=invalid"
                );

                return;
            }

            boolean success = orderDAO.updateStatus(
                    orderId,
                    newStatus,
                    note,
                    adminId
            );

            if (success) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/orders?action=detail&id="
                        + orderId + "&success=updated"
                );

            } else {

                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/orders?action=detail&id="
                        + orderId + "&error=transition"
                );
            }

        } catch (SQLException e) {

            throw new ServletException(
                    "Không thể cập nhật trạng thái đơn hàng", e
            );
        }
    }

    // =========================
    // UTIL
    // =========================
    private int getOrderId(HttpServletRequest request) {

        try {
            return Integer.parseInt(
                    request.getParameter("id")
            );
        } catch (Exception e) {
            return -1;
        }
    }

    private int getAdminId(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return -1;
        }

        Object user = session.getAttribute("authUser");

        if (user instanceof User) {
            return ((User) user).getId();
        }

        if (user instanceof Number) {
            return ((Number) user).intValue();
        }

        return -1;
    }
}
