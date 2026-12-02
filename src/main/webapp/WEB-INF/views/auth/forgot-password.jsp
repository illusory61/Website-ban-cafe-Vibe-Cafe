<%-- 
    Document   : forgot-password
    Created on : Nov 29, 2026, 9:40:13 PM
    Author     : Admin
--%>


<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>Quên mật khẩu | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/auth.css">
    </head>

    <body>

        <div class="forgot-container">

            <div class="auth-card">
                <c:if test="${not empty message}">
                    <div class="success">
                        <c:out value="${message}"/>
                    </div>
                </c:if>

                <c:if test="${not empty error}">
                    <div class="error">
                        <c:out value="${error}"/>
                    </div>
                </c:if>
                <div class="brand center">
                    <span class="brand-icon">☕</span>
                    <h1>Vibe Café</h1>
                </div>

                <h2>Quên mật khẩu?</h2>

                <p class="subtitle">
                    Nhập email của bạn để yêu cầu đặt lại mật khẩu.
                </p>

                <% if (request.getAttribute("message") != null) { %>
                <div class="success-message">
                    <%= request.getAttribute("message") %>
                </div>
                <% } %>

                <form action="${pageContext.request.contextPath}/forgot-password"
                      method="post">

                    <label for="email">Email tài khoản</label>

                    <input type="email"
                           id="email"
                           name="email"
                           required>

                    <button type="submit">
                        Gửi liên kết đặt lại mật khẩu
                    </button>

                </form>

                <div class="auth-footer">
                    <a href="${pageContext.request.contextPath}/login">
                        Quay lại đăng nhập
                    </a>
                </div>

            </div>

        </div>

    </body>
</html>
