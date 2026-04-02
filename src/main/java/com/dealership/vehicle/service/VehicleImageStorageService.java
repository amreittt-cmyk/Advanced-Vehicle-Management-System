package com.dealership.vehicle.service;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class VehicleImageStorageService {

    private final Path storageRoot = Path.of("runtime-uploads", "vehicle-images");

    public String store(MultipartFile file) {
        try {
            Files.createDirectories(storageRoot);
            String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
            String filename = UUID.randomUUID() + (extension == null || extension.isBlank() ? ".jpg" : "." + extension);
            Path target = storageRoot.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/vehicle-images/" + filename;
        } catch (IOException ex) {
            throw new RuntimeException("Unable to store uploaded image", ex);
        }
    }

    public Resource load(String filename) {
        try {
            Path file = storageRoot.resolve(filename).normalize();
            return new UrlResource(file.toUri());
        } catch (MalformedURLException ex) {
            throw new RuntimeException("Unable to load uploaded image", ex);
        }
    }
}


