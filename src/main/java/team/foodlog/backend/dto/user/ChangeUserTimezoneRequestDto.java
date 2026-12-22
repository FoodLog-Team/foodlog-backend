package team.foodlog.backend.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(
        description = "Request parameters for updating the user's time zone"
)
public record ChangeUserTimezoneRequestDto(

        @Schema(
                description = """
                        Java-supported time-zone ID used for calendar-day queries, such as
                        `Europe/Moscow` or `+03:00`.
                        """,
                example = "Europe/Moscow",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank
        String timezone

) {}
