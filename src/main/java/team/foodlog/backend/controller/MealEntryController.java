package team.foodlog.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import team.foodlog.backend.dto.meal.entry.MealEntryCreatedResponseDto;
import team.foodlog.backend.dto.meal.entry.MealEntryResponseDto;
import team.foodlog.backend.model.enums.PlateSize;
import team.foodlog.backend.model.enums.PlateType;
import team.foodlog.backend.service.meal.MealEntryService;

@Tag(
        name = "Meals",
        description = """
                Endpoints for creating meal entries and managing their products.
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
                    Creates a meal entry from two photos. Food recognition and nutrition
                    lookup run asynchronously. Use the returned ID to poll
                    GET /meals/{mealEntryId} for the processing status and results.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "202",
                    description = "Meal entry created. Asynchronous processing has been queued.",
                    content = @Content(
                            schema = @Schema(implementation = MealEntryCreatedResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = """
                            Invalid photo, unsupported image format, or invalid plate size.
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
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MealEntryCreatedResponseDto createEntry(
            @Parameter(
                    description = "First meal photo. JPEG, PNG, or WEBP; maximum size 10 MB.",
                    required = true
            )
            @RequestPart("photo1") MultipartFile photo1,
            @Parameter(
                    description = """
                            Second photo of the same meal from another angle.
                            JPEG, PNG, or WEBP; maximum size 10 MB.
                            """
            )
            @RequestPart(value = "photo2") MultipartFile photo2,
            @Parameter(
                    description = """
                            Approximate plate size used as a scale reference.
                            Required. SMALL corresponds to 22 cm, MEDIUM to 26 cm,
                            and LARGE to 30 cm.
                            """,
                    required = true,
                    schema = @Schema(
                            allowableValues = {"SMALL", "MEDIUM", "LARGE"}
                    )
            )
            @RequestParam(value = "plateSize")
            PlateSize plateSize,
            @Parameter(
                    description = "Required plate type used as a visual reference.",
                    required = true,
                    schema = @Schema(
                            allowableValues = {
                                    "DINNER_PLATE", "SIDE_PLATE", "DEEP_PLATE", "BOWL"
                            }
                    )
            )
            @RequestParam(value = "plateType")
            PlateType plateType
    ) {
        return service.create(photo1, photo2, plateSize, plateType);
    }

    @Operation(
            summary = "Get meal entry",
            description = """
                    Returns the current state of a meal entry owned by the authenticated user,
                    including its processing status, products, total weight, and nutrition
                    values. The result may be incomplete while processing is active.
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
