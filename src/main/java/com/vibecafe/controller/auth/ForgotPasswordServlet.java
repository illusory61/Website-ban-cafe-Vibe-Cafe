package com.vibecafe.controller.auth;

import com.vibecafe.dao.PasswordResetDAO;
import com.vibecafe.util.EmailUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private final PasswordResetDAO dao = new PasswordResetDAO();

    private static final SecureRandom RANDOM = new SecureRandom();

    private String generateToken() {

        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.getRequestDispatcher(
                "/WEB-INF/views/auth/forgot-password.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");

        if (email == null || email.isBlank()) {

            request.setAttribute(
                    "error",
                    "Vui lòng nhập email."
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/auth/forgot-password.jsp"
            ).forward(request, response);

            return;
        }

        email = email.trim();

        // Thông báo chung để không tiết lộ email có tồn tại hay không
        String genericMessage
                = "Nếu email tồn tại trong hệ thống, "
                + "liên kết đặt lại mật khẩu sẽ được gửi.";

        Integer userId = dao.findUserIdByEmail(email);

        if (userId != null) {

            String token = generateToken();

            boolean saved = dao.createToken(userId, token);

            if (saved) {

                String resetLink
                        = request.getScheme() + "://"
                        + request.getServerName()
                        + (request.getServerPort() == 80
                        || request.getServerPort() == 443
                        ? ""
                        : ":" + request.getServerPort())
                        + request.getContextPath()
                        + "/reset-password?token=" + token;

                try {

                    EmailUtil.sendResetPasswordEmail(
                            email,
                            resetLink
                    );

                } catch (Exception e) {

                    // Token đã lưu nhưng email gửi thất bại:
                    // thông báo chung, không hiển thị thông tin SMTP.
                    getServletContext().log(
                            "Gửi email đặt lại mật khẩu thất bại.",
                            e
                    );
                }
            }
        }

        request.setAttribute("message", genericMessage);

        request.getRequestDispatcher(
                "/WEB-INF/views/auth/forgot-password.jsp"
        ).forward(request, response);
    }
}
