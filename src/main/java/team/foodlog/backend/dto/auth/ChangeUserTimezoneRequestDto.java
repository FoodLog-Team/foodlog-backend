package team.foodlog.backend.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(
        description = "Request parameters for updating the user's time zone"
)
public record ChangeUserTimezoneRequestDto(

        @Schema(
                description = "Valid IANA time-zone ID used for the user's calendar-day queries.",
                example = "Europe/Moscow",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank
        String timezone

) {}
