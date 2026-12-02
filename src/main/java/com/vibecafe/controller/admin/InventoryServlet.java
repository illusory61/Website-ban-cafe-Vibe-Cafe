package com.vibecafe.controller.admin;

import com.vibecafe.dao.InventoryDAO;
import com.vibecafe.dao.InventoryTransactionDAO;
import com.vibecafe.model.Inventory;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/inventory")
public class InventoryServlet extends HttpServlet {

    private InventoryDAO inventoryDAO;
    private InventoryTransactionDAO transactionDAO;

    private static final int PAGE_SIZE = 10;

    @Override
    public void init() {

        inventoryDAO = new InventoryDAO();
        transactionDAO = new InventoryTransactionDAO();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if (action == null || action.isEmpty()) {
            action = "list";
        }

        switch (action) {

            case "import":
                showImport(request, response);
                break;

            case "adjust":
                showAdjust(request, response);
                break;

            case "history":
                showHistory(request, response);
                break;

            default:
                showList(request, response);
                break;
        }
    }

    private void showList(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");

        int page = parseInt(
                request.getParameter("page"),
                1
        );

        if (page < 1) {
            page = 1;
        }

        int total = inventoryDAO.count(keyword, status);

        int totalPages = Math.max(
                1,
                (int) Math.ceil(
                        (double) total / PAGE_SIZE
                )
        );

        if (page > totalPages) {
            page = totalPages;
        }

        request.setAttribute(
                "inventoryList",
                inventoryDAO.getPage(
                        keyword,
                        status,
                        page,
                        PAGE_SIZE
                )
        );

        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);
        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", total);

        request.setAttribute(
                "totalVariants",
                inventoryDAO.getTotalVariants()
        );

        request.setAttribute(
                "totalQuantity",
                inventoryDAO.getTotalQuantity()
        );

        request.setAttribute(
                "lowStockCount",
                inventoryDAO.getLowStockCount()
        );

        request.setAttribute(
                "outStockCount",
                inventoryDAO.getOutStockCount()
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/inventory/list.jsp"
        ).forward(request, response);
    }

    private void showImport(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setAttribute(
                "inventoryList",
                inventoryDAO.getAllVariants()
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/inventory/import.jsp"
        ).forward(request, response);
    }

    private void showAdjust(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setAttribute(
                "inventoryList",
                inventoryDAO.getAllVariants()
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/inventory/adjust.jsp"
        ).forward(request, response);
    }

    private void showHistory(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String type = request.getParameter("type");

        int page = parseInt(
                request.getParameter("page"),
                1
        );

        if (page < 1) {
            page = 1;
        }

        int total = transactionDAO.count(type);

        int totalPages = Math.max(
                1,
                (int) Math.ceil(
                        (double) total / PAGE_SIZE
                )
        );

        if (page > totalPages) {
            page = totalPages;
        }

        request.setAttribute(
                "transactionList",
                transactionDAO.getPage(
                        type,
                        page,
                        PAGE_SIZE
                )
        );

        request.setAttribute("type", type);
        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", total);

        request.setAttribute(
                "todayCount",
                transactionDAO.getTodayCount()
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/inventory/history.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if (action == null) {
            redirect(response, request, "error");
            return;
        }

        switch (action) {

            case "import":
                handleImport(request, response);
                break;

            case "adjust":
                handleAdjust(request, response);
                break;

            case "minStock":
                handleMinStock(request, response);
                break;

            default:
                redirect(response, request, "error");
                break;
        }
    }

    private void handleImport(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        int variantId = parseInt(
                request.getParameter("variantId"),
                0
        );

        int quantity = parseInt(
                request.getParameter("quantity"),
                0
        );

        String referenceCode
                = request.getParameter("referenceCode");

        String note = request.getParameter("note");

        Integer userId = getUserId(request);

        boolean success
                = inventoryDAO.changeStock(
                        variantId,
                        "IMPORT",
                        quantity,
                        referenceCode,
                        note,
                        userId
                );

        redirect(
                response,
                request,
                success ? "importSuccess" : "error"
        );
    }

    private void handleAdjust(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        int variantId = parseInt(
                request.getParameter("variantId"),
                0
        );

        int quantity = parseInt(
                request.getParameter("quantity"),
                0
        );

        String direction
                = request.getParameter("direction");

        String note = request.getParameter("note");

        if (quantity <= 0
                || (!"IN".equals(direction)
                && !"OUT".equals(direction))) {

            redirect(response, request, "error");
            return;
        }

        String referenceCode = "IN".equals(direction)
                ? "ADJUSTMENT_IN"
                : "ADJUSTMENT_OUT";

        Integer userId = getUserId(request);

        boolean success
                = inventoryDAO.changeStock(
                        variantId,
                        "ADJUSTMENT",
                        quantity,
                        referenceCode,
                        note,
                        userId
                );

        redirect(
                response,
                request,
                success ? "adjustSuccess" : "error"
        );
    }

    private void handleMinStock(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        int variantId = parseInt(
                request.getParameter("variantId"),
                0
        );

        int minStock = parseInt(
                request.getParameter("minStock"),
                -1
        );

        boolean success
                = inventoryDAO.updateMinStock(
                        variantId,
                        minStock
                );

        redirect(
                response,
                request,
                success ? "minStockSuccess" : "error"
        );
    }

    private Integer getUserId(
            HttpServletRequest request
    ) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        Object user = session.getAttribute("user");

        if (user == null) {
            return null;
        }

        /*
         * Điều chỉnh đoạn này theo Model User
         * đang sử dụng trong VibeCafe.
         */
        try {

            if (user instanceof Number) {
                return ((Number) user).intValue();
            }

            if (user instanceof com.vibecafe.model.User) {
                return ((com.vibecafe.model.User) user)
                        .getId();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    private int parseInt(
            String value,
            int defaultValue
    ) {

        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private void redirect(
            HttpServletResponse response,
            HttpServletRequest request,
            String message
    ) throws IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/admin/inventory?message="
                + message
        );
    }
}
