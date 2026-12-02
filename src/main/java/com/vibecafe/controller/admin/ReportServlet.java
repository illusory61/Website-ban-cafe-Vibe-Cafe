/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.vibecafe.controller.admin;

import com.vibecafe.dao.ReportDAO;
import com.vibecafe.model.CategoryReport;
import com.vibecafe.model.OrderStatusReport;
import com.vibecafe.model.ReportSummary;
import com.vibecafe.model.SalesReportPoint;
import com.vibecafe.model.TopProductReport;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/admin/reports")
public class ReportServlet extends HttpServlet {

    private ReportDAO reportDAO;

    @Override
    public void init() {
        reportDAO = new ReportDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        LocalDate today = LocalDate.now();

        LocalDate from = today.withDayOfMonth(1);
        LocalDate to = today;

        String fromParam = request.getParameter("from");
        String toParam = request.getParameter("to");

        try {
            if (fromParam != null && !fromParam.isBlank()) {
                from = LocalDate.parse(fromParam);
            }

            if (toParam != null && !toParam.isBlank()) {
                to = LocalDate.parse(toParam);
            }

        } catch (Exception e) {

            request.setAttribute(
                    "error",
                    "Ngày lọc không hợp lệ."
            );

            from = today.withDayOfMonth(1);
            to = today;
        }

        if (from.isAfter(to)) {

            request.setAttribute(
                    "error",
                    "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc."
            );

            from = today.withDayOfMonth(1);
            to = today;
        }

        Date sqlFrom = Date.valueOf(from);
        Date sqlTo = Date.valueOf(to);

        ReportSummary summary
                = reportDAO.getSummary(sqlFrom, sqlTo);

        List<SalesReportPoint> sales
                = reportDAO.getDailySales(sqlFrom, sqlTo);

        List<TopProductReport> topProducts
                = reportDAO.getTopProducts(sqlFrom, sqlTo);

        List<CategoryReport> categories
                = reportDAO.getCategoryReport(sqlFrom, sqlTo);

        List<OrderStatusReport> orderStatuses
                = reportDAO.getOrderStatusReport(sqlFrom, sqlTo);

        request.setAttribute("summary", summary);
        request.setAttribute("sales", sales);
        request.setAttribute("topProducts", topProducts);
        request.setAttribute("categories", categories);
        request.setAttribute("orderStatuses", orderStatuses);

        request.setAttribute("from", from.toString());
        request.setAttribute("to", to.toString());

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/reports/dashboard.jsp"
        ).forward(request, response);
    }
}
