package com.superstore.inventory.dto;

public record UploadCategoryStatus(
    String categoryCode,
    String categoryLabel,
    int minimumRequired,
    int currentCount,
    boolean mandatorySatisfied
) {
}
