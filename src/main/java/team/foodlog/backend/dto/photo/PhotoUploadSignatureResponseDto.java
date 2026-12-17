package team.foodlog.backend.dto.photo;

import java.util.List;

public record PhotoUploadSignatureResponseDto(

        String cloudName,

        String apiKey,

        List<PhotoUploadSignatureDto> photos

) {}
