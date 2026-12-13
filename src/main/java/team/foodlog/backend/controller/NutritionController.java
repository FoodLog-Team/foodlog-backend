package team.foodlog.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import team.foodlog.backend.dto.nutrition.DailyNutritionResponseDto;
import team.foodlog.backend.service.nutrition.NutritionService;

@Tag(
        name = "Nutrition",
        description = "Endpoints for retrieving daily nutrition totals."
)
@RestController
@RequestMapping("/nutrition")
@RequiredArgsConstructor
public class NutritionController {

    private final NutritionService nutritionService;

    @Operation(
            summary = "Get daily nutrition totals",
            description = """
                    Returns the authenticated user's nutrition totals for the specified date.
                    The date is interpreted in the user's time zone. The response includes
                    kcal, carbohydrates, protein, and fat totals.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Daily nutrition totals retrieved successfully.",
                    content = @Content(
                            schema = @Schema(implementation = DailyNutritionResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Missing or invalid date. Use ISO format YYYY-MM-DD."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized. A valid Bearer JWT access token is required."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while retrieving daily nutrition totals."
            )
    })
    @GetMapping("/daily")
    public DailyNutritionResponseDto getDailyNutrition(
            @Parameter(
                    description = "Calendar date for the nutrition summary in YYYY-MM-DD format.",
                    example = "2026-12-10",
                    required = true
            )
            @RequestParam LocalDate date
    ) {
        return nutritionService.getDailyNutrition(date);
    }

}
