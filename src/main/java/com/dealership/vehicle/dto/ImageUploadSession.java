package com.dealership.vehicle.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ImageUploadSession(
    String token,
    String mobileUploadUrl,
    String qrCodeUrl,
    String uploadedImageUrl,
    List<UploadedVehicleImage> uploadedImages,
    List<UploadCategoryStatus> categoryStatuses,
    boolean uploadChecklistComplete,
    LocalDateTime createdAt
) {
}


