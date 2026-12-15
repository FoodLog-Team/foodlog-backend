package team.foodlog.backend.dto.photo;

public record PhotoUploadSignatureDto(

        String publicId,

        long timestamp,

        String signature

) {}
