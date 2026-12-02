package com.vibecafe.controller.admin;

import com.vibecafe.dao.CustomerDAO;
import com.vibecafe.model.Customer;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/customers")
public class CustomerServlet extends HttpServlet {

    private CustomerDAO customerDAO;

    @Override
    public void init() {
        customerDAO = new CustomerDAO();
    }

    // ==============================
    // GET
    // ==============================
    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if ("detail".equals(action)) {
            showDetail(request, response);
            return;
        }

        if ("history".equals(action)) {
            showHistory(request, response);
            return;
        }

        showList(request, response);
    }

    // ==============================
    // DANH SÁCH
    // ==============================
    private void showList(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");

        if (status == null || status.trim().isEmpty()) {
            status = "ALL";
        }

        int page = 1;
        int pageSize = 10;

        try {
            page = Integer.parseInt(request.getParameter("page"));
            if (page < 1) {
                page = 1;
            }
        } catch (Exception ignored) {
        }

        int totalRecords = customerDAO.countFiltered(keyword, status);

        int totalPages = (int) Math.ceil(
                (double) totalRecords / pageSize
        );

        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }

        List<Customer> customers = customerDAO.getPage(
                keyword, status, page, pageSize
        );

        request.setAttribute("customers", customers);
        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);
        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalRecords", totalRecords);

        request.setAttribute("totalCustomers",
                customerDAO.countCustomers());

        request.setAttribute("activeCustomers",
                customerDAO.countActive());

        request.setAttribute("lockedCustomers",
                customerDAO.countLocked());

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/customers/list.jsp"
        ).forward(request, response);
    }

    // ==============================
    // CHI TIẾT
    // ==============================
    private void showDetail(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        int id = parseId(request);

        if (id <= 0) {
            response.sendRedirect(
                    request.getContextPath() + "/admin/customers"
            );
            return;
        }

        Customer customer = customerDAO.getById(id);

        if (customer == null) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/customers?error=notfound"
            );
            return;
        }

        request.setAttribute("customer", customer);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/customers/detail.jsp"
        ).forward(request, response);
    }

    // ==============================
    // LỊCH SỬ ĐƠN HÀNG
    // ==============================
    private void showHistory(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        int id = parseId(request);

        if (id <= 0) {
            response.sendRedirect(
                    request.getContextPath() + "/admin/customers"
            );
            return;
        }

        Customer customer = customerDAO.getById(id);

        if (customer == null) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/customers?error=notfound"
            );
            return;
        }

        List<Map<String, Object>> orders
                = customerDAO.getOrderHistory(id);

        request.setAttribute("customer", customer);
        request.setAttribute("orders", orders);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/customers/order-history.jsp"
        ).forward(request, response);
    }

    // ==============================
    // POST
    // ==============================
    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if ("lock".equals(action)) {
            changeStatus(request, response, "LOCKED");
            return;
        }

        if ("unlock".equals(action)) {
            changeStatus(request, response, "ACTIVE");
            return;
        }

        response.sendRedirect(
                request.getContextPath() + "/admin/customers"
        );
    }

    // ==============================
    // CẬP NHẬT TRẠNG THÁI
    // ==============================
    private void changeStatus(HttpServletRequest request,
            HttpServletResponse response,
            String status)
            throws IOException {

        int id = parseId(request);

        boolean success = id > 0
                && customerDAO.updateStatus(id, status);

        String result = success ? "success" : "error";

        response.sendRedirect(
                request.getContextPath()
                + "/admin/customers?action=detail&id="
                + id + "&result=" + result
        );
    }

    // ==============================
    // PARSE ID
    // ==============================
    private int parseId(HttpServletRequest request) {

        try {
            return Integer.parseInt(request.getParameter("id"));
        } catch (Exception e) {
            return -1;
        }
    }
}
