package com.superstore.inventory.controller;

import com.superstore.inventory.dto.ImageUploadSession;
import com.superstore.inventory.service.ImageUploadSessionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/upload-sessions")
public class ApiUploadSessionController {

    private final ImageUploadSessionService imageUploadSessionService;

    public ApiUploadSessionController(ImageUploadSessionService imageUploadSessionService) {
        this.imageUploadSessionService = imageUploadSessionService;
    }

    @GetMapping("/current")
    public ResponseEntity<ImageUploadSession> current(@RequestParam String token, HttpServletRequest request) {
        var session = imageUploadSessionService.getSession(token, request.getScheme(), request.getServerName(), request.getServerPort());
        return session == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(session);
    }
}
