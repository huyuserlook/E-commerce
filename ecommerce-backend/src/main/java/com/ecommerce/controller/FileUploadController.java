package com.ecommerce.controller;

import com.ecommerce.dto.ResponseDTO;
import com.ecommerce.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/uploads")
@RequiredArgsConstructor
@Slf4j
public class FileUploadController {

    private final FileUploadService fileUploadService;

    @PostMapping("/image")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            String filename = fileUploadService.uploadFile(file);

            Map<String, String> data = new HashMap<>();
            data.put("filename", filename);
            data.put("url", "/uploads/" + filename);

            log.info("Image uploaded: {}", filename);
            return ResponseEntity.ok(new ResponseDTO("success", "Upload hình ảnh thành công", data));
        } catch (IOException e) {
            log.error("Upload error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseDTO("error", e.getMessage(), null));
        }
    }

    @PostMapping("/multiple")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> uploadMultipleImages(@RequestParam("files") MultipartFile[] files) {
        try {
            Map<String, Object> result = new HashMap<>();
            result.put("count", files.length);

            for (MultipartFile file : files) {
                String filename = fileUploadService.uploadFile(file);
                log.info("Image uploaded: {}", filename);
            }

            return ResponseEntity.ok(
                    new ResponseDTO("success", "Upload thành công " + files.length + " hình ảnh", result)
            );
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseDTO("error", e.getMessage(), null));
        }
    }
}