package team.foodlog.backend.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

public record EmailAvailabilityResponseDto(

        @Schema(
                description = """
                        Indicates whether the email address is available for registration.
                        """,
                example = "true"
        )
        Boolean available

) {}
