package com.vibecafe.util;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.Part;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

public class UploadUtil {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private static final String UPLOAD_DIRECTORY
            = "assets/images/products";

    // =========================================
    // SAVE IMAGE
    // =========================================
    public static String saveImage(
            Part filePart,
            ServletContext context
    ) throws IOException {

        if (filePart == null || filePart.getSize() <= 0) {
            throw new IOException("File không hợp lệ.");
        }

        if (filePart.getSize() > MAX_FILE_SIZE) {
            throw new IOException("File vượt quá 5MB.");
        }

        String contentType = filePart.getContentType();

        String extension;

        if ("image/jpeg".equalsIgnoreCase(contentType)) {
            extension = ".jpg";
        } else if ("image/png".equalsIgnoreCase(contentType)) {
            extension = ".png";
        } else {
            throw new IOException(
                    "Chỉ hỗ trợ ảnh JPEG hoặc PNG."
            );
        }

        // Kiểm tra nội dung file thực sự là ảnh
        BufferedImage bufferedImage;

        try (InputStream input = filePart.getInputStream()) {
            bufferedImage = ImageIO.read(input);
        }

        if (bufferedImage == null) {
            throw new IOException(
                    "Nội dung file không phải ảnh hợp lệ."
            );
        }

        // Tạo tên file ngẫu nhiên
        String fileName = UUID.randomUUID().toString()
                + extension;

        // Lấy đường dẫn web application
        String applicationPath = context.getRealPath("/");

        if (applicationPath == null) {
            throw new IOException(
                    "Không xác định được đường dẫn ứng dụng."
            );
        }

        Path uploadPath = Paths.get(
                applicationPath, UPLOAD_DIRECTORY
        );

        // Tạo thư mục nếu chưa tồn tại
        Files.createDirectories(uploadPath);

        Path filePath = uploadPath.resolve(fileName);

        // Ghi file
        try (InputStream input = filePart.getInputStream()) {

            Files.copy(
                    input,
                    filePath
            );
        }

        // Trả về đường dẫn tương đối
        return UPLOAD_DIRECTORY + "/" + fileName;
    }
}
