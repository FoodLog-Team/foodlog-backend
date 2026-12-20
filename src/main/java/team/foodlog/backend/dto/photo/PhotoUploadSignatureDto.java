package team.foodlog.backend.dto.photo;

import io.swagger.v3.oas.annotations.media.Schema;

public record PhotoUploadSignatureDto(

        @Schema(description = "Unique Cloudinary public ID assigned to this upload.")
        String publicId,

        @Schema(description = "Unix timestamp to include in the signed Cloudinary upload.")
        long timestamp,

        @Schema(description = "Signature for the returned upload parameters; not the API secret.")
        String signature

) {}
