package team.foodlog.backend.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailAvailabilityRequestDto(

        @NotBlank
        @Email
        String email

) {}
