package team.foodlog.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import team.foodlog.backend.dto.meal.photo.MealEntryPhotoResponseDto;
import team.foodlog.backend.service.meal.MealEntryPhotoService;

@Tag(
        name = "Photos",
        description = "Endpoints for accessing meal photos."
)
@RestController
@RequiredArgsConstructor
@RequestMapping("/meals/{mealEntryId}/photos")
public class MealEntryPhotoController {

    private final MealEntryPhotoService service;

    @Operation(
            summary = "Get meal photo",
            description = "Returns photo metadata and its storage URL for a photo belonging "
                    + "to a meal entry owned by the authenticated user."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Meal photo retrieved successfully.",
                    content = @Content(
                            schema = @Schema(implementation = MealEntryPhotoResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Meal entry ID or photo ID is invalid."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer access token is required."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Photo was not found for the meal entry and authenticated user."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while retrieving the meal photo."
            )
    })
    @GetMapping("/{photoId}")
    public MealEntryPhotoResponseDto getById(
            @Parameter(description = "ID of the meal entry.", example = "1", required = true)
            @PathVariable Long mealEntryId,
            @Parameter(description = "ID of the photo.", example = "1", required = true)
            @PathVariable Long photoId
    ) {
        return service.getById(photoId, mealEntryId);
    }

}
