package com.vibecafe.controller.admin;

import com.vibecafe.dao.PaymentDAO;
import com.vibecafe.model.Payment;
import com.vibecafe.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/payments")
public class PaymentServlet extends HttpServlet {

    private PaymentDAO paymentDAO;

    @Override
    public void init() {
        paymentDAO = new PaymentDAO();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {

            String action = request.getParameter("action");

            if ("detail".equals(action)) {
                showDetail(request, response);
                return;
            }

            showList(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Lỗi quản lý thanh toán", e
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

        int count = paymentDAO.countFiltered(
                keyword, status
        );

        int totalPages = (int) Math.ceil(
                (double) count / pageSize
        );

        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }

        request.setAttribute(
                "payments",
                paymentDAO.getPage(
                        keyword, status, page, pageSize
                )
        );

        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);

        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("count", count);

        request.setAttribute(
                "pending",
                paymentDAO.countByStatus("PENDING")
        );

        request.setAttribute(
                "paid",
                paymentDAO.countByStatus("PAID")
        );

        request.setAttribute(
                "failed",
                paymentDAO.countByStatus("FAILED")
        );

        request.setAttribute(
                "refunded",
                paymentDAO.countByStatus("REFUNDED")
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/payments/list.jsp"
        ).forward(request, response);
    }

    private void showDetail(
            HttpServletRequest request,
            HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int id = getId(request);

        if (id <= 0) {
            response.sendRedirect(
                    request.getContextPath() + "/admin/payments"
            );
            return;
        }

        Payment payment = paymentDAO.getById(id);

        if (payment == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/payments?error=notfound"
            );

            return;
        }

        request.setAttribute("payment", payment);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/payments/detail.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if (!"confirm".equals(action)) {

            response.sendRedirect(
                    request.getContextPath() + "/admin/payments"
            );

            return;
        }

        try {

            int paymentId = getId(request);
            int adminId = getAdminId(request);
            String note = request.getParameter("note");

            if (paymentId <= 0 || adminId <= 0) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/payments?error=invalid"
                );

                return;
            }

            boolean success = paymentDAO.confirmPayment(
                    paymentId, adminId, note
            );

            if (success) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/payments?action=detail&id="
                        + paymentId + "&success=confirmed"
                );

            } else {

                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/payments?action=detail&id="
                        + paymentId + "&error=confirm"
                );
            }

        } catch (SQLException e) {

            throw new ServletException(
                    "Lỗi xác nhận thanh toán", e
            );
        }
    }

    private int getId(HttpServletRequest request) {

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

        Object user = session.getAttribute("user");

        if (user instanceof User) {
            return ((User) user).getId();
        }

        if (user instanceof Number) {
            return ((Number) user).intValue();
        }

        return -1;
    }
}
