package com.vibecafe.controller.admin;

import com.vibecafe.dao.ShipmentDAO;
import com.vibecafe.model.Shipment;
import com.vibecafe.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet("/admin/shipments")
public class ShipmentServlet extends HttpServlet {

    private ShipmentDAO shipmentDAO;

    @Override
    public void init() {
        shipmentDAO = new ShipmentDAO();
    }

    // ==============================
    // GET
    // ==============================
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

            if ("history".equals(action)) {
                showHistory(request, response);
                return;
            }

            showList(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Lỗi quản lý vận chuyển", e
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

        int count = shipmentDAO.countFiltered(
                keyword, status
        );

        int totalPages = (int) Math.ceil(
                (double) count / pageSize
        );

        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }

        request.setAttribute(
                "shipments",
                shipmentDAO.getPage(
                        keyword, status, page, pageSize
                )
        );

        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);

        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("count", count);

        request.setAttribute(
                "preparing",
                shipmentDAO.countByStatus("PREPARING")
        );

        request.setAttribute(
                "ready",
                shipmentDAO.countByStatus("READY")
        );

        request.setAttribute(
                "shipped",
                shipmentDAO.countByStatus("SHIPPED")
        );

        request.setAttribute(
                "transit",
                shipmentDAO.countByStatus("IN_TRANSIT")
        );

        request.setAttribute(
                "delivered",
                shipmentDAO.countByStatus("DELIVERED")
        );

        request.setAttribute(
                "failed",
                shipmentDAO.countByStatus("FAILED")
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/shipments/list.jsp"
        ).forward(request, response);
    }

    private void showDetail(
            HttpServletRequest request,
            HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int id = getId(request);

        if (id <= 0) {
            response.sendRedirect(
                    request.getContextPath() + "/admin/shipments"
            );
            return;
        }

        Shipment shipment = shipmentDAO.getById(id);

        if (shipment == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/shipments?error=notfound"
            );

            return;
        }

        request.setAttribute("shipment", shipment);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/shipments/detail.jsp"
        ).forward(request, response);
    }

    private void showHistory(
            HttpServletRequest request,
            HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int id = getId(request);

        Shipment shipment = shipmentDAO.getById(id);

        if (shipment == null) {

            response.sendRedirect(
                    request.getContextPath() + "/admin/shipments"
            );

            return;
        }

        request.setAttribute("shipment", shipment);

        request.setAttribute(
                "histories",
                shipmentDAO.getHistory(id)
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/shipments/history.jsp"
        ).forward(request, response);
    }

    // ==============================
    // POST
    // ==============================
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {

            int adminId = getAdminId(request);

            if (adminId <= 0) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/shipments?error=invalid"
                );

                return;
            }

            if ("create".equals(action)) {

                createShipment(request, response, adminId);
                return;
            }

            if ("updateInfo".equals(action)) {

                updateInfo(request, response, adminId);
                return;
            }

            if ("updateStatus".equals(action)) {

                updateStatus(request, response, adminId);
                return;
            }

            response.sendRedirect(
                    request.getContextPath() + "/admin/shipments"
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Lỗi xử lý vận chuyển", e
            );
        }
    }

    private void createShipment(
            HttpServletRequest request,
            HttpServletResponse response,
            int adminId) throws SQLException, IOException {

        int orderId = getOrderId(request);

        String carrier = request.getParameter("carrier");
        String trackingNumber = request.getParameter("trackingNumber");
        String note = request.getParameter("note");

        BigDecimal fee = getFee(request);

        if (orderId <= 0
                || carrier == null
                || carrier.trim().isEmpty()
                || fee == null
                || fee.signum() < 0) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/shipments?error=invalid"
            );

            return;
        }

        boolean success = shipmentDAO.createShipment(
                orderId,
                carrier.trim(),
                trackingNumber,
                fee,
                note,
                adminId
        );

        response.sendRedirect(
                request.getContextPath()
                + "/admin/shipments?success="
                + (success ? "created" : "failed")
        );
    }

    private void updateInfo(
            HttpServletRequest request,
            HttpServletResponse response,
            int adminId) throws SQLException, IOException {

        int shipmentId = getId(request);

        String carrier = request.getParameter("carrier");
        String trackingNumber = request.getParameter("trackingNumber");
        String note = request.getParameter("note");

        BigDecimal fee = getFee(request);

        if (shipmentId <= 0
                || carrier == null
                || carrier.trim().isEmpty()
                || fee == null
                || fee.signum() < 0) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/shipments?error=invalid"
            );

            return;
        }

        boolean success = shipmentDAO.updateInfo(
                shipmentId,
                carrier.trim(),
                trackingNumber,
                fee,
                note,
                adminId
        );

        response.sendRedirect(
                request.getContextPath()
                + "/admin/shipments?action=detail&id="
                + shipmentId
                + (success ? "&success=info" : "&error=info")
        );
    }

    private void updateStatus(
            HttpServletRequest request,
            HttpServletResponse response,
            int adminId) throws SQLException, IOException {

        int shipmentId = getId(request);

        String newStatus = request.getParameter("status");
        String note = request.getParameter("note");

        boolean success = shipmentDAO.updateStatus(
                shipmentId,
                newStatus,
                note,
                adminId
        );

        response.sendRedirect(
                request.getContextPath()
                + "/admin/shipments?action=detail&id="
                + shipmentId
                + (success ? "&success=status" : "&error=status")
        );
    }

    // ==============================
    // UTIL
    // ==============================
    private int getId(HttpServletRequest request) {

        try {
            return Integer.parseInt(
                    request.getParameter("id")
            );
        } catch (Exception e) {
            return -1;
        }
    }

    private int getOrderId(HttpServletRequest request) {

        try {
            return Integer.parseInt(
                    request.getParameter("orderId")
            );
        } catch (Exception e) {
            return -1;
        }
    }

    private BigDecimal getFee(HttpServletRequest request) {

        try {

            String value = request.getParameter("shippingFee");

            if (value == null || value.trim().isEmpty()) {
                return BigDecimal.ZERO;
            }

            return new BigDecimal(value.trim());

        } catch (Exception e) {
            return null;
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
