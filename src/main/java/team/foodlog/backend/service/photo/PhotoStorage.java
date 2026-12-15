package team.foodlog.backend.service.photo;

import team.foodlog.backend.dto.photo.PhotoUploadSignatureResponseDto;

public interface PhotoStorage {

    PhotoUploadSignatureResponseDto createUploadSignatures(Long userId);

    UploadedPhoto verifyUploadedPhoto(
            String publicId, String version, String signature, Long userId
    );

    String getUrl(String storageKey);

    void delete(String storageKey);

}
