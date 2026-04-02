package com.superstore.inventory.dto;

public record UploadedVehicleImage(
    String categoryCode,
    String categoryLabel,
    String imageUrl
) {
}
