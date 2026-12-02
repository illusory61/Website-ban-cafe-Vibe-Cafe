/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.vibecafe.controller.auth;

import com.vibecafe.dao.PasswordResetDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {

    private final PasswordResetDAO passwordResetDAO
            = new PasswordResetDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String token = request.getParameter("token");

        if (token == null || token.isBlank()) {

            request.setAttribute("error",
                    "Liên kết đặt lại mật khẩu không hợp lệ.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/reset-password.jsp"
            ).forward(request, response);

            return;
        }

        // Kiểm tra token trước khi hiển thị form
        if (!passwordResetDAO.isTokenValid(token)) {

            request.setAttribute("error",
                    "Token không hợp lệ hoặc đã hết hạn.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/reset-password.jsp"
            ).forward(request, response);

            return;
        }

        request.setAttribute("token", token);

        request.getRequestDispatcher(
                "/WEB-INF/views/auth/reset-password.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String token = request.getParameter("token");
        String password = request.getParameter("password");
        String confirmPassword
                = request.getParameter("confirmPassword");

        // Kiểm tra dữ liệu đầu vào
        if (token == null || password == null
                || confirmPassword == null
                || token.isBlank()
                || password.isBlank()
                || confirmPassword.isBlank()) {

            request.setAttribute("error",
                    "Vui lòng nhập đầy đủ thông tin.");

            request.setAttribute("token", token);

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/reset-password.jsp"
            ).forward(request, response);

            return;
        }

        // Kiểm tra độ dài mật khẩu
        if (password.length() < 8) {

            request.setAttribute("error",
                    "Mật khẩu phải có ít nhất 8 ký tự.");

            request.setAttribute("token", token);

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/reset-password.jsp"
            ).forward(request, response);

            return;
        }

        // Kiểm tra xác nhận mật khẩu
        if (!password.equals(confirmPassword)) {

            request.setAttribute("error",
                    "Mật khẩu xác nhận không khớp.");

            request.setAttribute("token", token);

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/reset-password.jsp"
            ).forward(request, response);

            return;
        }

        // Kiểm tra token hợp lệ
        if (!passwordResetDAO.isTokenValid(token)) {

            request.setAttribute("error",
                    "Token không hợp lệ hoặc đã hết hạn.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/reset-password.jsp"
            ).forward(request, response);

            return;
        }

        // Đổi mật khẩu
        boolean success = passwordResetDAO.resetPassword(
                token, password
        );

        if (success) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login?resetSuccess=1"
            );

        } else {

            request.setAttribute("error",
                    "Không thể đặt lại mật khẩu. Vui lòng thử lại.");

            request.setAttribute("token", token);

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/reset-password.jsp"
            ).forward(request, response);
        }
    }
}
