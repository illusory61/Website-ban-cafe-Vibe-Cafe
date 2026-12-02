<%-- 
    Document   : register
    Created on : Nov 29, 2026, 9:15:26 PM
    Author     : Admin
--%>


<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport"
              content="width=device-width, initial-scale=1.0">

        <title>Đăng ký | Vibe Café</title>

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

                <h2>Tạo tài khoản<br>của bạn</h2>

                <p>
                    Bắt đầu trải nghiệm không gian
                    cà phê Vibe Café.
                </p>

            </div>

            <div class="auth-right">

                <div class="auth-card">

                    <h2>Đăng ký</h2>

                    <p class="subtitle">
                        Tạo tài khoản khách hàng
                    </p>

                    <% if (request.getAttribute("error") != null) { %>
                    <div class="error-message">
                        <%= request.getAttribute("error") %>
                    </div>
                    <% } %>

                    <form action="${pageContext.request.contextPath}/register"
                          method="post">

                        <div class="form-group">
                            <label>Họ và tên</label>
                            <input type="text"
                                   name="fullName"
                                   required>
                        </div>

                        <div class="form-group">
                            <label>Email</label>
                            <input type="email"
                                   name="email"
                                   required>
                        </div>

                        <div class="form-group">
                            <label>Số điện thoại</label>
                            <input type="tel"
                                   name="phone">
                        </div>

                        <div class="form-group">
                            <label>Mật khẩu</label>
                            <input type="password"
                                   name="password"
                                   required
                                   minlength="8">
                        </div>

                        <div class="form-group">
                            <label>Xác nhận mật khẩu</label>
                            <input type="password"
                                   name="confirmPassword"
                                   required>
                        </div>

                        <button type="submit" class="btn-login">
                            Đăng ký
                        </button>

                    </form>

                    <div class="auth-footer">
                        <a href="${pageContext.request.contextPath}/login">
                            Đã có tài khoản? Đăng nhập
                        </a>
                    </div>

                </div>

            </div>

        </div>

    </body>
</html>
