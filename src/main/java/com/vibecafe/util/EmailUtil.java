package com.vibecafe.util;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;

import java.util.Properties;

public class EmailUtil {

    // Thay bằng email SMTP của bạn
    private static final String EMAIL
            = System.getenv("VIBECAFE_EMAIL");

    // Thay bằng mật khẩu ứng dụng SMTP
    private static final String APP_PASSWORD
            = System.getenv("VIBECAFE_EMAIL_PASSWORD");

    public static void sendResetPasswordEmail(
            String recipient,
            String resetLink
    ) throws MessagingException, UnsupportedEncodingException {

        if (EMAIL == null || APP_PASSWORD == null
                || EMAIL.isBlank() || APP_PASSWORD.isBlank()) {
            throw new IllegalStateException(
                    "Chưa cấu hình thông tin email SMTP."
            );
        }

        Properties props = new Properties();

        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");

        Session session = Session.getInstance(
                props,
                new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(
                        EMAIL, APP_PASSWORD
                );
            }
        }
        );

        MimeMessage message = new MimeMessage(session);

        message.setFrom(new InternetAddress(EMAIL, "Vibe Cafe"));
        message.setRecipient(
                Message.RecipientType.TO,
                new InternetAddress(recipient)
        );

        message.setSubject(
                "Vibe Cafe - Đặt lại mật khẩu",
                "UTF-8"
        );

        String html = """
            <div style="font-family:Arial,sans-serif;
                        max-width:600px;margin:auto;
                        padding:25px;color:#333">

                <h2 style="color:#6f4e37">
                    Vibe Cafe
                </h2>

                <h3>Đặt lại mật khẩu</h3>

                <p>
                    Bạn đã yêu cầu đặt lại mật khẩu
                    tài khoản Vibe Cafe.
                </p>

                <p>
                    Hãy nhấn nút bên dưới để tạo
                    mật khẩu mới.
                </p>

                <a href="%s"
                   style="display:inline-block;
                          padding:12px 25px;
                          background:#6f4e37;
                          color:white;
                          text-decoration:none;
                          border-radius:6px">
                    Đặt lại mật khẩu
                </a>

                <p>
                    Liên kết có hiệu lực trong 15 phút
                    và chỉ sử dụng một lần.
                </p>

                <p>
                    Nếu bạn không yêu cầu đặt lại mật khẩu,
                    hãy bỏ qua email này.
                </p>

                <p>Vibe Cafe</p>
            </div>
            """.formatted(resetLink);

        message.setContent(html, "text/html; charset=UTF-8");

        Transport.send(message);
    }
}
