package team.foodlog.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import team.foodlog.backend.dto.auth.ChangeUserTimezoneRequestDto;
import team.foodlog.backend.dto.auth.EmailAvailabilityRequestDto;
import team.foodlog.backend.dto.auth.EmailAvailabilityResponseDto;
import team.foodlog.backend.dto.auth.login.UserLoginRequestDto;
import team.foodlog.backend.dto.auth.register.UserRegistrationRequestDto;
import team.foodlog.backend.dto.auth.token.TokenPairDto;
import team.foodlog.backend.exception.handler.ErrorResponse;
import team.foodlog.backend.exception.handler.ValidationErrorResponse;
import team.foodlog.backend.security.common.UserDeletionService;
import team.foodlog.backend.security.jwt.AuthenticationService;
import team.foodlog.backend.security.refresh.RefreshTokenCookieFactory;

@Tag(
        name = "Authentication",
        description = """
                Authentication endpoints for user registration, login,
                access token refreshing and session management.
                
                Authentication uses a JWT access token and an opaque refresh token.
                Both tokens are returned in the response body.
                The refresh token is also stored in an HttpOnly cookie.
                """
)
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthenticationController {

    private static final String CACHE_CONTROL_HEADER_VALUE = "no-store";

    private final AuthenticationService authenticationService;

    private final UserDeletionService userDeletionService;

    private final RefreshTokenCookieFactory cookieFactory;

    @Operation(
            summary = "Register a new user",
            description = """
                    Creates a new user account and automatically authenticates the user.
                    
                    Requirements:
                    - Email must be valid and unique.
                    - Password must contain at least 8 characters.
                    - Password must contain at least one uppercase letter.
                    - Password must contain at least one lowercase letter.
                    - Password must contain at least one special character.
                    - Password must contain at least one digit.
                    - Time zone must be a time-zone ID supported by Java, such as
                      `Europe/Moscow` or `+03:00`.
                    
                    Successful registration:
                    - Creates a new user account.
                    - Generates a JWT access token valid for 15 minutes.
                    - Generates an opaque refresh token valid for 30 days.
                    - Returns both tokens in the response body.
                    - Stores the refresh token in an HttpOnly cookie.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = """
                            User successfully registered.
                            Access and refresh tokens are returned in the response body.
                            Refresh token cookie is also set.
                            """
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = """
                            Invalid registration data. Email, password, or time zone does not
                            satisfy validation requirements. Verify email format, password
                            requirements (8-32 characters, uppercase, lowercase, digit, special
                            character), and a time-zone ID supported by Java, such as
                            `Europe/Moscow` or `+03:00`.
                            """
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Conflict. An account with this email already exists."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = """
                            Internal server error. Mostly due to a race condition when two
                            identical registration requests arrive simultaneously
                            for the same email — behavior is identical to 409."""
            )
    })
    @SecurityRequirements
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenPairDto register(
            @Valid @RequestBody UserRegistrationRequestDto requestDto,
            HttpServletResponse response) {
        TokenPairDto tokenPair = authenticationService.register(requestDto);

        response.setHeader(HttpHeaders.CACHE_CONTROL, CACHE_CONTROL_HEADER_VALUE);
        this.addCookieHeader(response, tokenPair.refreshToken());

        return tokenPair;
    }

    @Operation(
            summary = "Authenticate user",
            description = """
                    Authenticates an existing user using email and password.
                    
                    Successful authentication:
                    - Validates user credentials.
                    - Generates a JWT access token valid for 15 minutes.
                    - Generates an opaque refresh token valid for 30 days.
                    - Returns both tokens in the response body.
                    - Stores the refresh token in an HttpOnly cookie.
                    
                    The access token must be used in the Authorization header
                    when accessing protected endpoints.
                    
                    Authorization format:
                    Bearer <access_token>
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = """
                            Authentication successful.
                            Access and refresh tokens returned in the response body.
                            Refresh token cookie also set.
                            """
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = """
                            Invalid request body.
                            Email or password fields are missing or malformed.
                            """
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = """
                            Unauthorized. The provided email or password is incorrect.
                            Returned when the user is not found or the password does not match."""
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = """
                            Internal server error.
                            An unexpected error occurred during authentication."""
            )
    })
    @SecurityRequirements
    @PostMapping("/login")
    public TokenPairDto login(
            @Valid @RequestBody UserLoginRequestDto requestDto,
            HttpServletResponse response) {
        TokenPairDto tokenPair = authenticationService.login(requestDto);

        response.setHeader(HttpHeaders.CACHE_CONTROL, CACHE_CONTROL_HEADER_VALUE);
        this.addCookieHeader(response, tokenPair.refreshToken());

        return tokenPair;
    }

    @Operation(
            summary = "Refresh access token",
            description = """
                    Generates a new access token and rotates the refresh token.
                    
                    Requires a valid refresh token stored in the HttpOnly cookie.
                    
                    Successful refresh:
                    - Validates the existing refresh token.
                    - Revokes the previous refresh token.
                    - Generates a new refresh token.
                    - Generates a new JWT access token.
                    - Returns both tokens in the response body.
                    - Updates the refresh token cookie.
                    
                    Refresh token lifetime: 30 days.
                    Access token lifetime: 15 minutes.
                    
                    Security:
                    - Refresh tokens cannot be reused after rotation.
                    - Expired or revoked refresh tokens are rejected.
                    - Refresh token reuse must not produce a valid token pair.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = """
                            Tokens successfully rotated.
                            New access and refresh tokens returned in the response body.
                            Refresh token cookie updated.
                            """
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = """
                            Unauthorized. Possible reasons:
                            - Refresh token is missing from the request cookie.
                            - Refresh token has expired (valid for 30 days).
                            - Refresh token has been revoked (e.g. after logout or rotation).
                            - Refresh token reuse detected — all sessions for the user are revoked
                            as a security measure."""
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = """
                            Not found. The refresh token does not exist in the database.
                            This may indicate the token was deleted, expired and cleaned up, or was
                            never created."""
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = """
                            Internal server error. An unexpected error occurred during token
                            rotation."""
            )
    })
    @SecurityRequirements
    @PostMapping("/refresh")
    public TokenPairDto refresh(
            @CookieValue(
                    name = RefreshTokenCookieFactory.COOKIE_NAME,
                    required = false
            ) String refreshToken,
            HttpServletResponse response) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Refresh token is missing");
        }

        TokenPairDto tokenPair = authenticationService.refresh(refreshToken);

        response.setHeader(HttpHeaders.CACHE_CONTROL, CACHE_CONTROL_HEADER_VALUE);
        this.addCookieHeader(response, tokenPair.refreshToken());

        return tokenPair;
    }

    @Operation(
            summary = "Logout current session",
            description = """
                    Logs out the user's current session by revoking the refresh token
                    and clearing the refresh token cookie.
                    
                    After logout:
                    - The refresh token cookie is cleared (max-age=0).
                    - The refresh token is revoked server-side and can no longer be used.
                    - The access token remains valid until it expires (15 minutes).
                    
                    To immediately invalidate the access token as well, the client should
                    discard it after calling this endpoint.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = """
                            Logout successful. Refresh token revoked and cookie cleared.
                            No content returned.
                            """
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = """
                            Not found. The refresh token provided in the cookie does not exist
                            in the database. The cookie will still be cleared on the client side."""
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = """
                            Internal server error.
                            An unexpected error occurred during logout.
                            """
            )
    })
    @SecurityRequirements
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(
            @CookieValue(
                    name = RefreshTokenCookieFactory.COOKIE_NAME,
                    required = false
            ) String refreshToken,
            HttpServletResponse response) {
        this.clearCookieHeader(response);

        if (refreshToken != null && !refreshToken.isBlank()) {
            authenticationService.logout(refreshToken);
        }
    }

    @Operation(
            summary = "Logout all sessions",
            description = """
                    Logs out the user from all active sessions by revoking all refresh tokens
                    associated with the authenticated user and clearing the refresh token cookie.
                    
                    This is useful when the user wants to terminate all active sessions at once,
                    for example after changing their password or suspecting unauthorized access.
                    
                    After logout-all:
                    - All refresh tokens for the user are revoked server-side.
                    - The refresh token cookie is cleared (max-age=0).
                    - All existing access tokens remain valid until they expire (15 minutes).
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = """
                            All sessions logged out successfully.
                            All refresh tokens revoked and cookie cleared. No content returned.
                            """
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = """
                            Unauthorized. Authentication token is missing, expired, or invalid.
                            This endpoint requires a valid Bearer JWT access token.
                            """
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = """
                            Internal server error.
                            An unexpected error occurred during logout-all.
                            """
            )
    })
    @PostMapping("/logout-all")
    public void logoutAll(HttpServletResponse response) {
        this.clearCookieHeader(response);

        authenticationService.logoutAll();
    }

    @Operation(
            summary = "Delete user account",
            description = """
                Permanently deletes the authenticated user's account and all associated data.
                
                - Revokes all refresh tokens.
                - Deletes the user and related database records through cascading deletion.
                - Schedules deletion of all associated meal photos after
                  the database transaction commits.
                - Clears the refresh token cookie.
                
                This operation cannot be undone.
                """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "User account successfully deleted"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication is required or the access token is invalid"
            )
    })
    @DeleteMapping("/delete-account")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(HttpServletResponse response) {
        this.clearCookieHeader(response);

        userDeletionService.delete();
    }

    @Operation(
            summary = "Check email availability",
            description = """
                Checks whether the provided email address is available for registration.

                The email must be provided as a query parameter.
                No request body or authentication is required.

                Response:
                - available = true: no account with this email was found.
                - available = false: an account with this email already exists.

                This endpoint does not reserve the email address.
                Its availability may change before registration is submitted.
                """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Email availability checked successfully.",
                    content = @Content(
                            schema = @Schema(
                                    implementation = EmailAvailabilityResponseDto.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = """
                        Invalid or missing email query parameter.
                        Email must not be blank and must have a valid email format.
                        """,
                    content = @Content(
                            schema = @Schema(
                                    implementation = ValidationErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while checking email availability.",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    @SecurityRequirements
    @GetMapping("/email-availability")
    public EmailAvailabilityResponseDto checkEmailAvailability(
            @Valid @ModelAttribute @ParameterObject EmailAvailabilityRequestDto requestDto
    ) {
        return authenticationService.checkEmailAvailability(requestDto);
    }

    @Operation(
            summary = "Update user time zone",
            description = """
                    Updates the authenticated user's time zone using a time-zone ID supported
                    by Java, such as the region ID `Europe/Moscow` or fixed offset `+03:00`.
                    The selected time zone is used to calculate calendar-day ranges for meal
                    entries and daily nutrition queries. Provide `timezone` as a query parameter.

                    Example: `PUT /auth/timezone?timezone=Europe%2FMoscow`
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User time zone updated successfully."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Missing or invalid time-zone ID."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer JWT access token is required."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while updating the user time zone.",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PutMapping("/timezone")
    public void changeTimezone(
            @Valid @ModelAttribute @ParameterObject ChangeUserTimezoneRequestDto requestDto
    ) {
        authenticationService.changeTimezone(requestDto);
    }

    private void addCookieHeader(HttpServletResponse response, String token) {
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookieFactory.create(token).toString()
        );
    }

    private void clearCookieHeader(HttpServletResponse response) {
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookieFactory.clear().toString()
        );
    }

}
