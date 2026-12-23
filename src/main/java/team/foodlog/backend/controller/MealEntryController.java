package team.foodlog.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import team.foodlog.backend.dto.meal.entry.CreateMealEntryRequestDto;
import team.foodlog.backend.dto.meal.entry.MealEntryCreatedResponseDto;
import team.foodlog.backend.dto.meal.entry.MealEntryResponseDto;
import team.foodlog.backend.dto.meal.entry.UpdateMealEntryNameRequestDto;
import team.foodlog.backend.service.meal.MealEntryService;

@Tag(
        name = "Meals",
        description = """
                Endpoints for creating meal entries, updating meal names, and managing products.
                All endpoints require a valid Bearer access token.
                """
)
@RestController
@RequestMapping("/meals")
@RequiredArgsConstructor
public class MealEntryController {

    private final MealEntryService service;

    @Operation(
            summary = "Create meal entry",
            description = """
                    Creates a meal entry from two photos uploaded directly by the client to
                    Cloudinary. Provide each photo's publicId, version, Cloudinary response
                    signature, and slot (PRIMARY or SECONDARY), together with plateSize and
                    plateType. The backend verifies that each photo belongs to the authenticated
                    user, checks the Cloudinary response signature and resource metadata, and
                    accepts JPEG, PNG, or WEBP photos up to 10 MB each. It stores the photo
                    storage keys and metadata in the database; photo bytes remain in Cloudinary.
                    After the meal and photo metadata transaction commits, asynchronous
                    recognition analyzes both photos together using the plate details, followed
                    by nutrition lookup and generation of a concise meal name. The response
                    includes the initial PENDING status and registered photo details. Poll
                    GET /meals/{mealEntryId} for the generated name and processing results.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "202",
                    description = "Meal entry and photo metadata created. "
                            + "Processing starts after commit.",
                    content = @Content(
                            schema = @Schema(implementation = MealEntryCreatedResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = """
                            Invalid request fields, missing or duplicate photo slot, photos that
                            refer to the same upload, invalid Cloudinary signature or resource
                            metadata, unsupported image format, photo larger than 10 MB, or
                            invalid plate size or type.
                            """
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer access token is required."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while creating the meal entry."
            )
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MealEntryCreatedResponseDto createEntry(
            @Valid @RequestBody CreateMealEntryRequestDto request
    ) {
        return service.create(request);
    }

    @Operation(
            summary = "Get meal entry",
            description = """
                    Returns the current state of a meal entry owned by the authenticated user,
                    including its name, processing status, products, total weight, and nutrition
                    values. The AI-generated name and result may be incomplete while processing
                    is active.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Meal entry retrieved successfully.",
                    content = @Content(
                            schema = @Schema(implementation = MealEntryResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer access token is required."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Meal entry was not found for the authenticated user."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while retrieving the meal entry."
            )
    })
    @GetMapping("/{mealEntryId}")
    public MealEntryResponseDto getEntry(
            @Parameter(description = "ID of the meal entry.", example = "1", required = true)
            @PathVariable Long mealEntryId
    ) {
        return service.getById(mealEntryId);
    }

    @Operation(
            summary = "Get meal entries by date",
            description = """
                    Returns the authenticated user's meal entries created on the specified date,
                    using the authenticated user's time zone. Entries are ordered from oldest to
                    newest. An empty list is returned when there are no entries for that date.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Meal entries retrieved successfully.",
                    content = @Content(
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = MealEntryResponseDto.class
                                    )
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid date. Expected the ISO format yyyy-MM-dd."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer access token is required."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while retrieving meal entries."
            )
    })
    @GetMapping
    public List<MealEntryResponseDto> getEntryByDate(
            @Parameter(
                    description = "Date to retrieve meal entries for, in ISO format yyyy-MM-dd.",
                    example = "2026-12-10",
                    required = true,
                    schema = @Schema(type = "string", format = "date")
            )
            @RequestParam LocalDate date
    ) {
        return service.getByDate(date);
    }

    @Operation(
            summary = "Update meal name",
            description = """
                    Updates the name of a meal entry owned by the authenticated user.
                    The name is provided as a required query parameter.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Meal name updated successfully.",
                    content = @Content(
                            schema = @Schema(implementation = MealEntryResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "The name query parameter is missing or blank."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer access token is required."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Meal entry was not found for the authenticated user."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while updating the meal name."
            )
    })
    @PutMapping("/{mealEntryId}")
    public MealEntryResponseDto updateName(
            @PathVariable Long mealEntryId,
            @Valid @ModelAttribute @ParameterObject UpdateMealEntryNameRequestDto requestDto
    ) {
        return service.updateName(mealEntryId, requestDto);
    }

    @Operation(
            summary = "Delete meal entry",
            description = """
                Permanently deletes a meal entry owned by the authenticated user,
                including its associated products and photos.
                """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Meal entry deleted successfully. No response body is returned."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer access token is required."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Meal entry was not found for the authenticated user."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while deleting the meal entry."
            )
    })
    @DeleteMapping("/{mealEntryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEntry(
            @Parameter(description = "ID of the meal entry.", example = "1", required = true)
            @PathVariable Long mealEntryId
    ) {
        service.deleteById(mealEntryId);
    }
}
