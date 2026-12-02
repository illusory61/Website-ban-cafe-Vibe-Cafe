<%-- 
    Document   : login
    Created on : Nov 29, 2026, 9:14:44 PM
    Author     : Admin
--%>


<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport"
              content="width=device-width, initial-scale=1.0">

        <title>Đăng nhập | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/auth.css">
    </head>

    <body>

        <div class="auth-container">

            <div class="auth-left">
                <div class="brand">
                    <span class="brand-icon">☕</span>
                    <h1>Vibe Café</h1>
                </div>

                <h2>Chào mừng<br>đến với Vibe Café</h2>

                <p>
                    Không gian quản trị dành cho hệ thống
                    kinh doanh cà phê.
                </p>

                <div class="coffee-decoration">
                    VIBE<br>COFFEE
                </div>
            </div>

            <div class="auth-right">

                <div class="auth-card">

                    <h2>Đăng nhập</h2>

                    <p class="subtitle">
                        Đăng nhập vào hệ thống quản trị
                    </p>

                    <% if (request.getAttribute("error") != null) { %>
                    <div class="error-message">
                        <%= request.getAttribute("error") %>
                    </div>
                    <% } %>

                    <% if ("1".equals(request.getParameter("registered"))) { %>
                    <div class="success-message">
                        Đăng ký thành công.
                    </div>
                    <% } %>

                    <form action="${pageContext.request.contextPath}/login"
                          method="post">

                        <div class="form-group">
                            <label>Email</label>

                            <input type="email"
                                   name="email"
                                   placeholder="Nhập email"
                                   autocomplete="username"
                                   required>
                        </div>

                        <div class="form-group">
                            <label>Mật khẩu</label>

                            <input type="password"
                                   name="password"
                                   placeholder="Nhập mật khẩu"
                                   autocomplete="current-password"
                                   required>
                        </div>

                        <div class="form-options">
                            <a href="${pageContext.request.contextPath}/forgot-password">
                                Quên mật khẩu?
                            </a>
                        </div>

                        <button type="submit" class="btn-login">
                            Đăng nhập
                        </button>

                    </form>

                    <div class="auth-footer">
                        <a href="${pageContext.request.contextPath}/register">
                            Đăng ký tài khoản
                        </a>
                    </div>

                </div>

            </div>

        </div>

    </body>
</html>
