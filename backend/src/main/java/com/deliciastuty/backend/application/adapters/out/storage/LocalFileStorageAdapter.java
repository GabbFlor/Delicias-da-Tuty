package com.deliciastuty.backend.application.adapters.out.storage;

import com.deliciastuty.backend.application.domain.ports.out.FileStorageOutputPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

@Component
public class LocalFileStorageAdapter implements FileStorageOutputPort {

    @Value("${app.upload.dir}")
    private String uploadDir;

    private static final Map<String, String> ALLOWED_MIME_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp"
    );

    @Override
    public String saveProductImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file cannot be empty.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.containsKey(contentType)) {
            throw new IllegalArgumentException("Invalid format. Only JPG, PNG and WEBP allowed.");
        }

        try {
            Path productsDir = Paths.get(uploadDir, "products").toAbsolutePath().normalize();
            Files.createDirectories(productsDir);

            String extension = ALLOWED_MIME_TYPES.get(contentType);
            String fileName = UUID.randomUUID() + extension;
            Path targetLocation = productsDir.resolve(fileName);

            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            return "/uploads/products/" + fileName;
        } catch (IOException ex) {
            System.out.println(Arrays.toString(ex.getStackTrace()));

            throw new RuntimeException("Error during saving imagem on disk.", ex);
        }
    }

    @Override
    public void deleteFileByUrl(String fileUrl) {
        if (fileUrl == null || !fileUrl.startsWith("/uploads/")) {
            return;
        }

        try {
            String relativePath = fileUrl.substring("/uploads/".length());
            Path filePath = Paths.get(uploadDir).resolve(relativePath).toAbsolutePath().normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException ignored) {
            // Evita quebrar a requisição principal caso o arquivo antigo já não exista no disco
        }
    }
}