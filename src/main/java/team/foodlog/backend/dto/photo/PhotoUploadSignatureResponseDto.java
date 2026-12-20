package team.foodlog.backend.dto.photo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record PhotoUploadSignatureResponseDto(

        @Schema(description = "Cloudinary cloud name used to form the direct upload URL.")
        String cloudName,

        @Schema(description = "Cloudinary API key; this is not the API secret.")
        String apiKey,

        @Schema(description = "Two upload parameter sets, one for each meal photo.")
        List<PhotoUploadSignatureDto> photos

) {}
