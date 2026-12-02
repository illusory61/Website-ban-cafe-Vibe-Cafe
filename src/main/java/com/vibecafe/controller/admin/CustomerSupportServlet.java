package com.vibecafe.controller.admin;

import com.vibecafe.dao.CustomerSupportDAO;
import com.vibecafe.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/support")
public class CustomerSupportServlet extends HttpServlet {

    private final CustomerSupportDAO dao =
            new CustomerSupportDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("detail".equals(action)) {
            int id = parseId(request);

            request.setAttribute("support",
                    dao.getById(id));

            request.getRequestDispatcher(
                "/WEB-INF/views/admin/support/detail.jsp"
            ).forward(request, response);

            return;
        }

        String keyword = request.getParameter("keyword");

        request.setAttribute("supports", dao.getAll(keyword));
        request.setAttribute("keyword",
                keyword == null ? "" : keyword);

        request.getRequestDispatcher(
            "/WEB-INF/views/admin/support/list.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        User user = session == null ? null :
            (User) session.getAttribute("authUser");

        if (user == null || user.getRoleId() != 1) {
            response.sendError(403);
            return;
        }

        int id = parseId(request);
        String message = request.getParameter("response");
        String status = request.getParameter("status");

        if (message == null || message.isBlank()) {
            response.sendRedirect(
                request.getContextPath()
                + "/admin/support?action=detail&id="
                + id + "&error=empty"
            );
            return;
        }

        boolean success = dao.updateSupport(
            id, user.getId(), message.trim(), status
        );

        response.sendRedirect(
            request.getContextPath()
            + "/admin/support?action=detail&id="
            + id + (success ? "&success=1" : "&error=1")
        );
    }

    private int parseId(HttpServletRequest request) {
        try {
            return Integer.parseInt(
                request.getParameter("id")
            );
        } catch (Exception e) {
            return -1;
        }
    }
}
