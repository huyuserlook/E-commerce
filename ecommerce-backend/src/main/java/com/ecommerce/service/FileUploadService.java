package com.ecommerce.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileUploadService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${file.allowed-extensions}")
    private String allowedExtensions;

    @Value("${file.max-file-size}")
    private long maxFileSize;

    public String uploadFile(MultipartFile file) throws IOException {
        // Validate file
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File không được trống");
        }

        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("File vượt quá kích thước tối đa");
        }

        // Get file extension
        String originalFileName = file.getOriginalFilename();
        String fileExtension = originalFileName.substring(originalFileName.lastIndexOf(".") + 1).toLowerCase();

        // Check if extension is allowed
        if (!allowedExtensions.contains(fileExtension)) {
            throw new IllegalArgumentException("Định dạng file không được phép: " + fileExtension);
        }

        // Create upload directory if not exists
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename
        String filename = UUID.randomUUID().toString() + "." + fileExtension;
        Path filePath = uploadPath.resolve(filename);

        // Save file
        try {
            Files.write(filePath, file.getBytes());
            log.info("File uploaded successfully: {}", filename);
            return filename;
        } catch (IOException e) {
            log.error("Error uploading file", e);
            throw new IOException("Lỗi upload file", e);
        }
    }

    public void deleteFile(String filename) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(filename);
        if (Files.exists(filePath)) {
            Files.delete(filePath);
            log.info("File deleted: {}", filename);
        }
    }

    public byte[] getFile(String filename) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(filename);
        if (Files.exists(filePath)) {
            return Files.readAllBytes(filePath);
        }
        throw new IOException("File not found: " + filename);
    }
}