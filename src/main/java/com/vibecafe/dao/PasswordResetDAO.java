package com.vibecafe.dao;

import com.vibecafe.util.DBConnection;
import com.vibecafe.util.PasswordUtil;

import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

public class PasswordResetDAO {

    // Tìm user theo email
    public Integer findUserIdByEmail(String email) {

        String sql = "SELECT id FROM users WHERE email = ?";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Tạo token và lưu token hash
    public boolean createToken(int userId, String token) {

        String hash = hashToken(token);

        String sql = """
            UPDATE password_reset_tokens
            SET used_at = SYSUTCDATETIME()
            WHERE user_id = ? AND used_at IS NULL;

            INSERT INTO password_reset_tokens
                (user_id, token_hash, expires_at)
            VALUES
                (?, ?, DATEADD(MINUTE, 15, SYSUTCDATETIME()));
            """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (Statement st = conn.createStatement(); PreparedStatement ps = conn.prepareStatement(
                    """
                    INSERT INTO password_reset_tokens
                        (user_id, token_hash, expires_at)
                    VALUES
                        (?, ?, DATEADD(MINUTE, 15, SYSUTCDATETIME()))
                    """
            )) {

                // Vô hiệu hóa token cũ
                st.executeUpdate(
                        "UPDATE password_reset_tokens "
                        + "SET used_at = SYSUTCDATETIME() "
                        + "WHERE user_id = " + userId
                        + " AND used_at IS NULL"
                );

                ps.setInt(1, userId);
                ps.setString(2, hash);

                ps.executeUpdate();

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Kiểm tra token hợp lệ
    public boolean isTokenValid(String token) {

        if (token == null || token.isBlank()) {
            return false;
        }

        String sql = """
            SELECT id
            FROM password_reset_tokens
            WHERE token_hash = ?
              AND used_at IS NULL
              AND expires_at > SYSUTCDATETIME()
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, hashToken(token));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Đặt lại mật khẩu và vô hiệu hóa token
    public boolean resetPassword(String token, String newPassword) {

        if (token == null || token.isBlank()
                || newPassword == null || newPassword.isBlank()) {
            return false;
        }

        String tokenHash = hashToken(token);
        String passwordHash = PasswordUtil.hashPassword(newPassword);

        String sql = """
            SELECT user_id
            FROM password_reset_tokens
            WHERE token_hash = ?
              AND used_at IS NULL
              AND expires_at > SYSUTCDATETIME()
            """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                int userId;

                // Khóa token trong giao dịch để tránh dùng đồng thời
                try (PreparedStatement ps = conn.prepareStatement(
                        """
                    SELECT user_id
                    FROM password_reset_tokens WITH (UPDLOCK, HOLDLOCK)
                    WHERE token_hash = ?
                      AND used_at IS NULL
                      AND expires_at > SYSUTCDATETIME()
                    """
                )) {

                    ps.setString(1, tokenHash);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }

                        userId = rs.getInt("user_id");
                    }
                }

                // Cập nhật mật khẩu
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE users SET password = ?, "
                        + "updated_at = SYSUTCDATETIME() WHERE id = ?"
                )) {

                    ps.setString(1, passwordHash);
                    ps.setInt(2, userId);

                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                // Đánh dấu token đã sử dụng
                try (PreparedStatement ps = conn.prepareStatement(
                        """
                    UPDATE password_reset_tokens
                    SET used_at = SYSUTCDATETIME()
                    WHERE token_hash = ? AND used_at IS NULL
                    """
                )) {

                    ps.setString(1, tokenHash);

                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                // Vô hiệu hóa các token còn lại của người dùng
                try (PreparedStatement ps = conn.prepareStatement(
                        """
                    UPDATE password_reset_tokens
                    SET used_at = SYSUTCDATETIME()
                    WHERE user_id = ?
                      AND used_at IS NULL
                    """
                )) {

                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // SHA-256 token
    private String hashToken(String token) {

        try {

            MessageDigest digest
                    = MessageDigest.getInstance("SHA-256");

            byte[] bytes = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder hex = new StringBuilder();

            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }

            return hex.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
