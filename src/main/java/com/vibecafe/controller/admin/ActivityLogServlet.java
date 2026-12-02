/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.vibecafe.controller.admin;

import com.vibecafe.dao.ActivityLogDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/activity-logs")
public class ActivityLogServlet extends HttpServlet {

    private ActivityLogDAO dao;

    @Override
    public void init() {
        dao = new ActivityLogDAO();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String keyword = request.getParameter("keyword");
        String module = request.getParameter("module");

        int page = 1;
        int pageSize = 15;

        try {
            page = Integer.parseInt(
                    request.getParameter("page")
            );

            if (page < 1) {
                page = 1;
            }

        } catch (Exception ignored) {
        }

        int total = dao.count(keyword, module);

        int totalPages = Math.max(
                1,
                (int) Math.ceil(total / (double) pageSize)
        );

        if (page > totalPages) {
            page = totalPages;
        }

        request.setAttribute(
                "logs",
                dao.getPage(keyword, module, page, pageSize)
        );

        request.setAttribute(
                "modules",
                dao.getModules()
        );

        request.setAttribute("keyword", keyword);
        request.setAttribute("module", module);
        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/activity/list.jsp"
        ).forward(request, response);
    }
}
