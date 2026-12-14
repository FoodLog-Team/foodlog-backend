package team.foodlog.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import team.foodlog.backend.dto.meal.photo.MealEntryPhotoResponseDto;
import team.foodlog.backend.service.meal.MealEntryPhotoService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/meals/{mealEntryId}/photos")
public class MealEntryPhotoController {

    private final MealEntryPhotoService service;

    @GetMapping("/{photoId}")
    public MealEntryPhotoResponseDto getById(
            @PathVariable Long mealEntryId, @PathVariable Long photoId
    ) {
        return service.getById(photoId, mealEntryId);
    }

}
