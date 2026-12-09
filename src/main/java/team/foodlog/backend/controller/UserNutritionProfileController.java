package team.foodlog.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import team.foodlog.backend.dto.nutrition.profile.UpdateUserNutritionProfileRequestDto;
import team.foodlog.backend.dto.nutrition.profile.UserNutritionProfileResponseDto;
import team.foodlog.backend.service.nutrition.profile.UserNutritionProfileService;

@Tag(
        name = "Nutrition Profile",
        description = """
                Endpoints for managing the user's nutrition profile.
                
                The nutrition profile stores the user's physical characteristics
                (date of birth, height, weight, sex) and fitness
                preferences (activity level, weight goal).
                This data is used to calculate personalized nutrition recommendations.
                
                A profile is created automatically when a user registers.
                It can be partially updated at any time.
                
                Requires authentication via Bearer token in the Authorization header.
                """
)
@RestController
@RequestMapping("/nutrition-profile")
@RequiredArgsConstructor
public class UserNutritionProfileController {

    private final UserNutritionProfileService userNutritionProfileService;

    @Operation(
            summary = "Get nutrition profile",
            description = """
                    Returns the authenticated user's nutrition profile, including physical
                    characteristics and fitness preferences. A default profile is created
                    automatically during registration.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Nutrition profile retrieved successfully.",
                    content = @Content(
                            schema = @Schema(
                                    implementation = UserNutritionProfileResponseDto.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer JWT access token is required."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No nutrition profile exists for the authenticated user."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while retrieving the nutrition profile."
            )
    })
    @GetMapping
    public UserNutritionProfileResponseDto getProfile() {
        return userNutritionProfileService.getProfile();
    }

    @Operation(
            summary = "Update nutrition profile",
            description = """
                    Partially updates the authenticated user's existing nutrition profile.
                    
                    Only the fields included in the request body will be updated. Fields that are
                    omitted will retain their current values. This allows updating individual
                    attributes (e.g., only the weight) without resubmitting the entire profile.
                    
                    If the user does not have an existing profile, this request will fail.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = """
                            Nutrition profile updated successfully. Returns the updated profile.
                            """,
                    content = @Content(
                            schema = @Schema(
                                    implementation = UserNutritionProfileResponseDto.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = """
                            Bad request. Invalid field values.
                            For example: user under 18 years old, height outside 120–230 cm,
                            or weight outside 30–300 kg.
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
                    responseCode = "404",
                    description = """
                            Not found. No nutrition profile exists for this user.
                            Profiles are created automatically during registration.
                            """
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = """
                            Internal server error.
                            An unexpected error occurred while updating the profile.
                            """
            )
    })
    @PatchMapping
    public UserNutritionProfileResponseDto update(
            @Valid @RequestBody UpdateUserNutritionProfileRequestDto requestDto) {
        return userNutritionProfileService.update(requestDto);
    }

}
