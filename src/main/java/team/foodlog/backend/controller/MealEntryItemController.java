package team.foodlog.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import team.foodlog.backend.dto.meal.item.CreateMealEntryItemRequestDto;
import team.foodlog.backend.dto.meal.item.MealEntryItemNutritionInfoRequestedResponseDto;
import team.foodlog.backend.dto.meal.item.MealEntryItemResponseDto;
import team.foodlog.backend.dto.meal.item.UpdateMealEntryItemNameRequestDto;
import team.foodlog.backend.dto.meal.item.UpdateMealEntryItemNutritionRequestDto;
import team.foodlog.backend.dto.meal.item.UpdateMealEntryItemWeightRequestDto;
import team.foodlog.backend.service.meal.MealEntryItemService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/meals/{mealEntryId}/products")
public class MealEntryItemController {

    private final MealEntryItemService service;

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
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MealEntryItemNutritionInfoRequestedResponseDto addProduct(
            @PathVariable Long mealEntryId,
            @Valid @RequestBody CreateMealEntryItemRequestDto requestDto
    ) {
        return service.create(mealEntryId, requestDto);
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
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PutMapping("/{productId}/name")
    public MealEntryItemNutritionInfoRequestedResponseDto updateProductName(
            @Parameter(description = "ID of the meal entry.", example = "1", required = true)
            @PathVariable Long mealEntryId,
            @Parameter(description = "ID of the product.", example = "15", required = true)
            @PathVariable Long productId,
            @Valid @RequestBody UpdateMealEntryItemNameRequestDto requestDto
    ) {
        return service.updateName(mealEntryId, productId, requestDto);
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
    @PutMapping("/{productId}/weight")
    public MealEntryItemResponseDto updateProductWeight(
            @Parameter(description = "ID of the meal entry.", example = "1", required = true)
            @PathVariable Long mealEntryId,
            @Parameter(description = "ID of the product.", example = "15", required = true)
            @PathVariable Long productId,
            @Valid @RequestBody UpdateMealEntryItemWeightRequestDto requestDto
    ) {
        return service.updateWeight(mealEntryId, productId, requestDto);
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
    @PatchMapping("/{productId}/nutrition")
    public MealEntryItemResponseDto updateProductNutrition(
            @Parameter(description = "ID of the meal entry.", example = "1", required = true)
            @PathVariable Long mealEntryId,
            @Parameter(description = "ID of the product.", example = "15", required = true)
            @PathVariable Long productId,
            @Valid @RequestBody UpdateMealEntryItemNutritionRequestDto requestDto
    ) {
        return service.updateNutrition(mealEntryId, productId, requestDto);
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
    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(
            @Parameter(description = "ID of the meal entry.", example = "1", required = true)
            @PathVariable Long mealEntryId,
            @Parameter(description = "ID of the product.", example = "15", required = true)
            @PathVariable Long productId
    ) {
        service.deleteById(mealEntryId, productId);
    }

}
