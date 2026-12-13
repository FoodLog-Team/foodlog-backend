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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import team.foodlog.backend.dto.meal.CreateMealEntryItemRequestDto;
import team.foodlog.backend.dto.meal.MealEntryCreatedResponseDto;
import team.foodlog.backend.dto.meal.MealEntryItemNutritionInfoRequestedResponseDto;
import team.foodlog.backend.dto.meal.MealEntryItemResponseDto;
import team.foodlog.backend.dto.meal.MealEntryResponseDto;
import team.foodlog.backend.dto.meal.UpdateMealEntryItemNameRequestDto;
import team.foodlog.backend.dto.meal.UpdateMealEntryItemNutritionRequestDto;
import team.foodlog.backend.dto.meal.UpdateMealEntryItemWeightRequestDto;
import team.foodlog.backend.model.enums.PlateSize;
import team.foodlog.backend.model.enums.PlateType;
import team.foodlog.backend.service.meal.MealEntryItemService;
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
public class MealController {

    private final MealEntryService mealEntryService;

    private final MealEntryItemService mealEntryItemService;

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
        return mealEntryService.create(photo1, photo2, plateSize, plateType);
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
        return mealEntryService.getById(mealEntryId);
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
        return mealEntryService.getByDate(date);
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
        mealEntryService.deleteById(mealEntryId);
    }

    @Operation(
            summary = "Add product manually",
            description = """
                    Adds a product to an existing meal entry. Nutrition information is looked
                    up asynchronously using the provided product name. The endpoint returns
                    immediately; poll GET /meals/{mealEntryId} for the item status.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "202",
                    description = "Product creation accepted. No response body is returned."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = """
                            Invalid request body. The name and positive weight are required.
                            """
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
                    description = "Unexpected error while accepting the product."
            )
    })
    @PostMapping("/{mealEntryId}/products")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MealEntryItemNutritionInfoRequestedResponseDto addProduct(
            @PathVariable Long mealEntryId,
            @Valid @RequestBody CreateMealEntryItemRequestDto requestDto
    ) {
        return mealEntryItemService.create(mealEntryId, requestDto);
    }

    @Operation(
            summary = "Update product name",
            description = """
                    Replaces the product's name and starts a new asynchronous nutrition lookup
                    for the updated name. The existing item ID and weight are retained.

                    If the submitted name is equal to the current name (case-insensitive after
                    trimming), no update or new lookup is performed and the endpoint returns
                    204 No Content.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "202",
                    description = """
                            Name update accepted. Nutrition lookup has been queued.
                            The response contains the item ID, PENDING status, and request time.
                            """,
                    content = @Content(
                            schema = @Schema(
                                    implementation =
                                            MealEntryItemNutritionInfoRequestedResponseDto.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = """
                            The submitted name matches the current name. Nothing was changed
                            and no nutrition lookup was started.
                            """
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request body. Name must not be blank."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer access token is required."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Meal entry item was not found for the authenticated user."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while accepting the name update."
            )
    })
    @PutMapping("/{mealEntryId}/products/{productId}/name")
    public ResponseEntity<MealEntryItemNutritionInfoRequestedResponseDto> updateProductName(
            @Parameter(description = "ID of the meal entry.", example = "1", required = true)
            @PathVariable Long mealEntryId,
            @Parameter(description = "ID of the product.", example = "15", required = true)
            @PathVariable Long productId,
            @Valid @RequestBody UpdateMealEntryItemNameRequestDto requestDto
    ) {
        MealEntryItemNutritionInfoRequestedResponseDto response =
                mealEntryItemService.updateName(mealEntryId, productId, requestDto);

        if (response == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.accepted().body(response);
    }

    @Operation(
            summary = "Update product weight",
            description = """
                    Replaces the product's weight in grams. Nutrition values per 100 grams
                    remain unchanged; total calories and macronutrients are recalculated using
                    the updated weight. The updated product is returned.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product weight updated successfully.",
                    content = @Content(
                            schema = @Schema(implementation = MealEntryItemResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request body. Weight must be greater than zero."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer access token is required."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Meal entry item was not found for the authenticated user."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while updating the product weight."
            )
    })
    @PutMapping("/{mealEntryId}/products/{productId}/weight")
    public MealEntryItemResponseDto updateProductWeight(
            @Parameter(description = "ID of the meal entry.", example = "1", required = true)
            @PathVariable Long mealEntryId,
            @Parameter(description = "ID of the product.", example = "15", required = true)
            @PathVariable Long productId,
            @Valid @RequestBody UpdateMealEntryItemWeightRequestDto requestDto
    ) {
        return mealEntryItemService.updateWeight(mealEntryId, productId, requestDto);
    }

    @Operation(
            summary = "Partially update product nutrition",
            description = """
                    Updates one or more nutrition values per 100 grams. Only non-null fields
                    included in the request are changed; omitted or null fields retain their
                    current values. At least one nutrition field must be provided.

                    The updated product is returned with its total nutrition values recalculated
                    using its current weight.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product nutrition information updated successfully.",
                    content = @Content(
                            schema = @Schema(implementation = MealEntryItemResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = """
                            Invalid request body. At least one nutrition field must be provided.
                            Provided values must be zero or greater.
                            """
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer access token is required."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Meal entry item was not found for the authenticated user."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while updating product nutrition."
            )
    })
    @PatchMapping("/{mealEntryId}/products/{productId}/nutrition")
    public MealEntryItemResponseDto updateProductNutrition(
            @Parameter(description = "ID of the meal entry.", example = "1", required = true)
            @PathVariable Long mealEntryId,
            @Parameter(description = "ID of the product.", example = "15", required = true)
            @PathVariable Long productId,
            @Valid @RequestBody UpdateMealEntryItemNutritionRequestDto requestDto
    ) {
        return mealEntryItemService.updateNutrition(mealEntryId, productId, requestDto);
    }

    @Operation(
            summary = "Delete product",
            description = """
                Deletes a product from the specified meal entry.
                Products with PENDING status cannot be deleted while their nutrition
                lookup is in progress. Items with COMPLETED or FAILED status can be deleted.
                """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Product deleted successfully. No response body is returned."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer access token is required."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = """
                        Product was not found in the specified meal entry
                        for the authenticated user.
                        """
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Product cannot be deleted while its nutrition lookup is pending."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while deleting the product."
            )
    })
    @DeleteMapping("/{mealEntryId}/products/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(
            @Parameter(description = "ID of the meal entry.", example = "1", required = true)
            @PathVariable Long mealEntryId,
            @Parameter(description = "ID of the product.", example = "15", required = true)
            @PathVariable Long productId
    ) {
        mealEntryItemService.deleteById(mealEntryId, productId);
    }

}
