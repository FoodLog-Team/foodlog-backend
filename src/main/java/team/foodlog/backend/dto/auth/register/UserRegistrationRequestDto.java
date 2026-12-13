package team.foodlog.backend.dto.auth.register;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.Objects;
import org.hibernate.validator.constraints.Length;
import team.foodlog.backend.dto.auth.login.StrongPassword;

@Schema(
        description = "Request payload for registering a new user account",
        example = """
                {
                    "email": "newuser@example.com",
                    "password": "SecureP@ss1",
                    "confirmPassword": "SecureP@ss1",
                    "timezone": "Europe/Moscow"
                }"""
)
public record UserRegistrationRequestDto(

        @Schema(
                description = "User's email address. Must be a valid and unique email format.",
                example = "newuser@example.com",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank
        @Email
        String email,

        @Schema(
                description = """
                        User's password. Must be between 8 and 32 characters.
                        Must contain at least one uppercase letter, one lowercase letter,
                        one digit, and one special character.""",
                example = "SecureP@ss1",
                minLength = 8,
                maxLength = 32,
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank
        @StrongPassword
        @Length(min = 8, max = 32)
        String password,

        @Schema(
                description = """
                        User's password confirmation. Must be identical to 'password' field""",
                example = "SecureP@ss1",
                minLength = 8,
                maxLength = 32,
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank
        @Length(min = 8, max = 32)
        String confirmPassword,

        @Schema(
                description = "Java-supported time-zone ID, e.g. Europe/Moscow or +03:00.",
                example = "Europe/Moscow",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank
        String timezone

) {

    @AssertTrue(message = "Passwords do not match")
    public boolean isPasswordsMatch() {
        return Objects.equals(password, confirmPassword);
    }

}
