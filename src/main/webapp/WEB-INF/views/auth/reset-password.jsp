<%-- 
    Document   : reset-password
    Created on : Nov 29, 2026, 10:25:05 PM
    Author     : Admin
--%>


<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport"
              content="width=device-width, initial-scale=1.0">

        <title>Đặt lại mật khẩu | Vibe Cafe</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/auth.css">

        <style>
            .reset-container {
                width: 100%;
                max-width: 450px;
                margin: 80px auto;
                padding: 35px;
                background: #fff;
                border-radius: 16px;
                box-shadow: 0 8px 30px rgba(0,0,0,.08);
            }

            .reset-container h2 {
                text-align: center;
                color: #6f4e37;
                margin-bottom: 12px;
            }

            .reset-container p {
                text-align: center;
                color: #777;
                margin-bottom: 25px;
            }

            .reset-container label {
                display: block;
                margin-bottom: 8px;
                font-weight: 600;
            }

            .reset-container input {
                width: 100%;
                padding: 12px;
                border: 1px solid #ddd;
                border-radius: 8px;
                margin-bottom: 18px;
                box-sizing: border-box;
            }

            .reset-container button {
                width: 100%;
                border: none;
                padding: 13px;
                border-radius: 8px;
                background: #6f4e37;
                color: white;
                font-size: 16px;
                cursor: pointer;
            }

            .reset-container button:hover {
                background: #543a29;
            }

            .error {
                background: #ffe5e5;
                color: #b42318;
                padding: 12px;
                border-radius: 8px;
                margin-bottom: 15px;
            }

            .success {
                background: #e5f5e9;
                color: #216e39;
                padding: 12px;
                border-radius: 8px;
                margin-bottom: 15px;
            }

            .back-login {
                display: block;
                margin-top: 20px;
                text-align: center;
                color: #6f4e37;
                text-decoration: none;
            }
        </style>
    </head>

    <body>

        <div class="reset-container">

            <h2>Đặt lại mật khẩu</h2>

            <p>
                Hãy tạo mật khẩu mới cho tài khoản Vibe Cafe.
            </p>

            <c:if test="${not empty error}">
                <div class="error">
                    <c:out value="${error}"/>
                </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/reset-password"
                  method="post">

                <input type="hidden"
                       name="token"
                       value="<c:out value='${token}'/>">

                <label for="password">
                    Mật khẩu mới
                </label>

                <input type="password"
                       id="password"
                       name="password"
                       placeholder="Nhập mật khẩu mới"
                       minlength="8"
                       maxlength="72"
                       autocomplete="new-password"
                       required>

                <label for="confirmPassword">
                    Xác nhận mật khẩu
                </label>

                <input type="password"
                       id="confirmPassword"
                       name="confirmPassword"
                       placeholder="Nhập lại mật khẩu"
                       minlength="8"
                       maxlength="72"
                       autocomplete="new-password"
                       required>

                <button type="submit">
                    Cập nhật mật khẩu
                </button>

            </form>

            <a class="back-login"
               href="${pageContext.request.contextPath}/login">
                Quay lại đăng nhập
            </a>

        </div>

    </body>
</html>
