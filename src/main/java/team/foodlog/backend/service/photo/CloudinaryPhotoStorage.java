package team.foodlog.backend.service.photo;

import com.cloudinary.Cloudinary;
import com.cloudinary.api.exceptions.ApiException;
import com.cloudinary.utils.ObjectUtils;
import java.io.IOException;
import java.time.Clock;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import team.foodlog.backend.dto.photo.PhotoUploadSignatureDto;
import team.foodlog.backend.dto.photo.PhotoUploadSignatureResponseDto;
import team.foodlog.backend.exception.InvalidPhotoException;
import team.foodlog.backend.exception.PhotoStorageException;
import team.foodlog.backend.model.enums.PhotoFormat;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "photo-storage", name = "provider", havingValue = "cloudinary",
        matchIfMissing = true
)
public class CloudinaryPhotoStorage implements PhotoStorage {

    private final Cloudinary cloudinary;

    private final Clock clock;

    @Override
    public PhotoUploadSignatureResponseDto createUploadSignatures(Long userId) {
        return new PhotoUploadSignatureResponseDto(
                cloudinary.config.cloudName,
                cloudinary.config.apiKey,
                List.of(createUploadSignature(userId), createUploadSignature(userId))
        );
    }

    @Override
    public UploadedPhoto verifyUploadedPhoto(
            String publicId, String version, String signature, Long userId
    ) {
        String expectedPrefix = "foodlog/users/" + userId + "/meal-photos/";

        if (!publicId.startsWith(expectedPrefix)
                || !isUuid(publicId.substring(expectedPrefix.length()))) {
            throw new InvalidPhotoException("Uploaded photo does not belong to the user");
        }

        if (!version.matches("[0-9]+")) {
            throw new InvalidPhotoException("Uploaded photo version is invalid");
        }

        if (!cloudinary.verifyApiResponseSignature(publicId, version, signature)) {
            throw new InvalidPhotoException("Invalid photo upload response signature");
        }

        Map<?, ?> metadata = getUploadedPhotoMetadata(publicId);
        validateMetadata(metadata, publicId, version);

        return new UploadedPhoto(
                publicId,
                getPhotoFormat(metadata.get("format")),
                ((Number) metadata.get("bytes")).longValue()
        );
    }

    private Map<?, ?> getUploadedPhotoMetadata(String publicId) {
        try {
            return cloudinary.api().resource(
                    publicId,
                    Map.of("resource_type", "image")
            );
        } catch (ApiException e) {
            String message = e.getMessage();

            if (message != null && (message.contains("404"))) {
                throw new InvalidPhotoException("Uploaded photo was not found");
            }

            throw new PhotoStorageException("Failed to verify uploaded photo", e);
        } catch (Exception e) {
            throw new PhotoStorageException("Failed to verify uploaded photo", e);
        }
    }

    @Override
    public String getUrl(String storageKey) {
        return cloudinary.url()
                .secure(true)
                .resourceType("image")
                .type("upload")
                .generate(storageKey);
    }

    @Override
    public void delete(String storageKey) {
        try {
            Map<?, ?> result = cloudinary.uploader().destroy(
                    storageKey,
                    ObjectUtils.asMap(
                            "resource_type", "image",
                            "type", "upload",
                            "invalidate", true
                    )
            );

            if (!"ok".equals(result.get("result"))) {
                throw new IllegalStateException(
                        "Failed to delete photo from Cloudinary: " + result
                );
            }
        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to delete photo from Cloudinary", e
            );
        }
    }

    private PhotoUploadSignatureDto createUploadSignature(Long userId) {
        String publicId = "foodlog/users/" + userId + "/meal-photos/" + UUID.randomUUID();

        long timestamp = clock.instant().getEpochSecond();

        Map<String, Object> parameters = Map.of(
                "public_id", publicId,
                "timestamp", timestamp,
                "overwrite", false
        );

        String signature = cloudinary.apiSignRequest(
                parameters, cloudinary.config.apiSecret, cloudinary.config.signatureVersion
        );

        return new PhotoUploadSignatureDto(publicId, timestamp, signature);
    }

    private void validateMetadata(Map<?, ?> metadata, String publicId, String version) {
        if (!"image".equals(metadata.get("resource_type"))) {
            throw new InvalidPhotoException("Uploaded resource is not an image");
        }

        if (!publicId.equals(metadata.get("public_id"))) {
            throw new InvalidPhotoException("Uploaded photo identifier does not match");
        }

        if (!version.equals(String.valueOf(metadata.get("version")))) {
            throw new InvalidPhotoException("Uploaded photo version does not match");
        }

        if (!(metadata.get("bytes") instanceof Number bytes) || bytes.longValue() <= 0) {
            throw new InvalidPhotoException("Uploaded photo size is invalid");
        }

    }

    private PhotoFormat getPhotoFormat(Object formatValue) {
        if (!(formatValue instanceof String formatName)) {
            throw new InvalidPhotoException("Uploaded photo format is invalid");
        }

        return switch (formatName.toLowerCase(Locale.ROOT)) {
            case "jpg", "jpeg" -> PhotoFormat.JPEG;
            case "png" -> PhotoFormat.PNG;
            case "webp" -> PhotoFormat.WEBP;
            default -> throw new InvalidPhotoException(
                    "Unsupported photo format: " + formatName
            );
        };
    }

    private boolean isUuid(String value) {
        try {
            return UUID.fromString(value).toString().equals(value);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
