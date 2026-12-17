package team.foodlog.backend.service.photo;

import team.foodlog.backend.model.enums.PhotoFormat;

public record UploadedPhoto(String storageKey, PhotoFormat format, long sizeBytes) {}
