package com.example.backend.controller;

import com.example.backend.service.S3FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class FileUploadController {

    private final S3FileUploadService s3FileUploadService;

    @PostMapping("/profile")
    public ResponseEntity<Map<String, String>> uploadProfileImage(@RequestParam("file") MultipartFile file) {
        String fileUrl = s3FileUploadService.uploadFile(file, "profiles");
        return ResponseEntity.ok(Map.of("imageUrl", fileUrl));
    }


    @PostMapping("/post")
    public ResponseEntity<Map<String, String>> uploadPostImage(@RequestParam("file") MultipartFile file) {
        String fileUrl = s3FileUploadService.uploadFile(file, "posts");
        return ResponseEntity.ok(Map.of("imageUrl", fileUrl));
    }
}
