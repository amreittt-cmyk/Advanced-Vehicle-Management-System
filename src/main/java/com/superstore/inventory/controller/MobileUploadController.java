package com.superstore.inventory.controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import com.superstore.inventory.service.ImageUploadSessionService;
import com.superstore.inventory.service.VehicleImageStorageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;

@Controller
@RequestMapping
public class MobileUploadController {

    private final ImageUploadSessionService imageUploadSessionService;
    private final VehicleImageStorageService vehicleImageStorageService;

    public MobileUploadController(ImageUploadSessionService imageUploadSessionService,
                                  VehicleImageStorageService vehicleImageStorageService) {
        this.imageUploadSessionService = imageUploadSessionService;
        this.vehicleImageStorageService = vehicleImageStorageService;
    }

    @GetMapping("/mobile/vehicle-image-upload")
    public String mobileUploadPage(@RequestParam String token, HttpServletRequest request, Model model) {
        var session = imageUploadSessionService.getSession(token, request.getScheme(), request.getServerName(), request.getServerPort());
        model.addAttribute("session", session);
        model.addAttribute("token", token);
        model.addAttribute("categoryStatuses", session == null ? java.util.List.of() : session.categoryStatuses());
        return "mobile-vehicle-upload";
    }

    @PostMapping("/mobile/vehicle-image-upload")
    public String uploadFromPhone(@RequestParam String token,
                                  @RequestParam String categoryCode,
                                  @RequestParam(value = "cameraPhotos", required = false) MultipartFile[] cameraPhotos,
                                  @RequestParam(value = "galleryPhotos", required = false) MultipartFile[] galleryPhotos,
                                  HttpServletRequest request,
                                  Model model) {
        java.util.List<String> uploadedUrls = new java.util.ArrayList<>();
        if (cameraPhotos != null) {
            for (MultipartFile photo : cameraPhotos) {
                if (!photo.isEmpty()) {
                    uploadedUrls.add(vehicleImageStorageService.store(photo));
                }
            }
        }
        if (galleryPhotos != null) {
            for (MultipartFile photo : galleryPhotos) {
                if (!photo.isEmpty()) {
                    uploadedUrls.add(vehicleImageStorageService.store(photo));
                }
            }
        }
        imageUploadSessionService.attachUploadedImages(token, categoryCode, uploadedUrls);
        var session = imageUploadSessionService.getSession(token, request.getScheme(), request.getServerName(), request.getServerPort());
        model.addAttribute("session", session);
        model.addAttribute("token", token);
        model.addAttribute("categoryStatuses", session == null ? java.util.List.of() : session.categoryStatuses());
        model.addAttribute("successMessage", "Photos uploaded successfully. You can keep uploading the remaining required categories.");
        return "mobile-vehicle-upload";
    }

    @GetMapping(value = "/mobile/vehicle-image-upload/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qrCode(@RequestParam String token, HttpServletRequest request) throws Exception {
        var session = imageUploadSessionService.getSession(token, request.getScheme(), request.getServerName(), request.getServerPort());
        if (session == null) {
            return ResponseEntity.notFound().build();
        }
        var matrix = new QRCodeWriter().encode(session.mobileUploadUrl(), BarcodeFormat.QR_CODE, 260, 260);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", outputStream);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(outputStream.toByteArray());
    }

    @GetMapping("/uploads/vehicle-images/{filename:.+}")
    public ResponseEntity<Resource> uploadedVehicleImage(@PathVariable String filename) throws Exception {
        Resource resource = vehicleImageStorageService.load(filename);
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        String contentType = Files.probeContentType(resource.getFile().toPath());
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(contentType == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : contentType))
            .body(resource);
    }
}
