package team.foodlog.backend.controller;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import team.foodlog.backend.dto.nutrition.DailyNutritionResponseDto;
import team.foodlog.backend.service.nutrition.NutritionService;

@RestController
@RequestMapping("/nutrition")
@RequiredArgsConstructor
public class NutritionController {

    private final NutritionService nutritionService;

    @GetMapping("/daily")
    public DailyNutritionResponseDto getDailyNutrition(@RequestParam LocalDate date) {
        return nutritionService.getDailyNutrition(date);
    }

}
