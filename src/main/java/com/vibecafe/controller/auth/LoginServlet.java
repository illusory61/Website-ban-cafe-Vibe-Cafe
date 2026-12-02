package com.vibecafe.controller.auth;

import com.vibecafe.dao.UserDAO;
import com.vibecafe.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/WEB-INF/views/auth/login.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || password == null
                || email.isBlank() || password.isBlank()) {

            request.setAttribute("error",
                    "Vui lòng nhập email và mật khẩu.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/login.jsp"
            ).forward(request, response);

            return;
        }

        User user = userDAO.login(email.trim(), password);

        if (user == null) {

            request.setAttribute("error",
                    "Email hoặc mật khẩu không chính xác.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/login.jsp"
            ).forward(request, response);

            return;
        }

        // Không cho phép role Customer truy cập Admin
        if (user.getRoleId() != 1) {

            request.setAttribute("error",
                    "Tài khoản không có quyền truy cập Admin.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/login.jsp"
            ).forward(request, response);

            return;
        }

        HttpSession oldSession = request.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession session = request.getSession(true);

        session.setAttribute("authUser", user);
        session.setAttribute("roleId", user.getRoleId());
        session.setAttribute("roleName", user.getRoleName());

        session.setMaxInactiveInterval(30 * 60);

        response.sendRedirect(
                request.getContextPath() + "/admin/dashboard"
        );
    }
}
