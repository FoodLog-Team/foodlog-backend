package team.foodlog.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import team.foodlog.backend.dto.user.ChangeUserTimezoneRequestDto;
import team.foodlog.backend.dto.user.UserOverviewResponseDto;
import team.foodlog.backend.exception.handler.ErrorResponse;
import team.foodlog.backend.security.refresh.RefreshTokenCookieFactory;
import team.foodlog.backend.service.user.UserService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    private final RefreshTokenCookieFactory cookieFactory;

    @Operation(
            summary = "Get current user's overview",
            description = "Returns the authenticated user's email, nutrition profile, "
                    + "and current nutrition target."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User overview retrieved successfully.",
                    content = @Content(
                            schema = @Schema(implementation = UserOverviewResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer access token is required."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User was not found for the authenticated user."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while retrieving the user overview."
            )
    })
    @GetMapping("/me")
    public UserOverviewResponseDto getOverview() {
        return userService.getOverview();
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
    @DeleteMapping("/me/delete-account")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(HttpServletResponse response) {
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookieFactory.clear().toString()
        );

        userService.delete();
    }

    @Operation(
            summary = "Update user time zone",
            description = """
                    Updates the authenticated user's time zone using a time-zone ID supported
                    by Java, such as the region ID `Europe/Moscow` or fixed offset `+03:00`.
                    The selected time zone is used to calculate calendar-day ranges for meal
                    entries and daily nutrition queries. Provide `timezone` as a query parameter.

                    Example: `PUT /api/users/me/timezone?timezone=Europe%2FMoscow`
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
    @PutMapping("/me/timezone")
    public void changeTimezone(
            @Valid @ModelAttribute @ParameterObject ChangeUserTimezoneRequestDto requestDto
    ) {
        userService.changeTimezone(requestDto);
    }

}
