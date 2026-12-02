<%-- 
    Document   : maintainance
    Created on : Nov 30, 2026, 6:41:45 PM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="vi">
    <head>

        <meta charset="UTF-8">

        <meta name="viewport"
              content="width=device-width, initial-scale=1.0">

        <title>Vibe Café - Bảo trì</title>

        <style>

            * {
                box-sizing: border-box;
            }

            body {
                margin: 0;
                min-height: 100vh;
                display: flex;
                align-items: center;
                justify-content: center;
                background: #f7f1e8;
                font-family: Arial, sans-serif;
                color: #4b3026;
            }

            .maintenance-box {
                width: min(90%, 600px);
                padding: 40px;
                text-align: center;
                background: #fff;
                border-radius: 18px;
                box-shadow: 0 10px 30px rgba(60, 40, 30, 0.08);
            }

            .maintenance-box h1 {
                font-size: 30px;
                margin-bottom: 15px;
            }

            .maintenance-box p {
                color: #8b766b;
                line-height: 1.8;
            }

            .maintenance-icon {
                font-size: 60px;
                margin-bottom: 20px;
            }

        </style>

    </head>

    <body>

        <div class="maintenance-box">

            <div class="maintenance-icon">☕</div>

            <h1>Vibe Café đang bảo trì</h1>

            <p>
                Website đang được nâng cấp để mang đến
                trải nghiệm tốt hơn.
            </p>

            <p>
                Vui lòng quay lại sau.
            </p>

        </div>

    </body>
</html>