package com.vibecafe.controller.auth;

import com.vibecafe.dao.UserDAO;
import com.vibecafe.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/WEB-INF/views/auth/register.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String confirmPassword
                = request.getParameter("confirmPassword");

        if (fullName == null || email == null
                || password == null || confirmPassword == null
                || fullName.isBlank() || email.isBlank()
                || password.isBlank()) {

            request.setAttribute("error",
                    "Vui lòng nhập đầy đủ thông tin.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/register.jsp"
            ).forward(request, response);

            return;
        }

        if (!password.equals(confirmPassword)) {

            request.setAttribute("error",
                    "Mật khẩu xác nhận không khớp.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/register.jsp"
            ).forward(request, response);

            return;
        }

        if (userDAO.emailExists(email.trim())) {

            request.setAttribute("error",
                    "Email đã được sử dụng.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/register.jsp"
            ).forward(request, response);

            return;
        }

        // Role Customer: ID = 3 trong dữ liệu khởi tạo
        User user = new User();

        user.setRoleId(3);
        user.setFullName(fullName.trim());
        user.setEmail(email.trim());
        user.setPhone(phone);
        user.setPassword(password);

        if (userDAO.register(user)) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login?registered=1"
            );

        } else {

            request.setAttribute("error",
                    "Đăng ký thất bại.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/register.jsp"
            ).forward(request, response);
        }
    }
}
