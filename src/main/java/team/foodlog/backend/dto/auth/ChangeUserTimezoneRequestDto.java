package team.foodlog.backend.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record ChangeUserTimezoneRequestDto(

        @NotBlank
        String timezone

) {}
