package team.foodlog.backend.service.nutrition;

import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.foodlog.backend.dto.nutrition.DailyNutritionResponseDto;
import team.foodlog.backend.dto.nutrition.projection.DailyNutritionProjection;
import team.foodlog.backend.repository.MealEntryItemRepository;
import team.foodlog.backend.security.jwt.AuthenticatedUserIdSupplier;
import team.foodlog.backend.security.jwt.AuthenticatedUserTimezoneProvider;

@Service
@RequiredArgsConstructor
public class NutritionService {

    private final MealEntryItemRepository mealEntryItemRepository;

    private final AuthenticatedUserIdSupplier userIdSupplier;

    private final AuthenticatedUserTimezoneProvider userTimezoneProvider;

    @Transactional(readOnly = true)
    public DailyNutritionResponseDto getDailyNutrition(LocalDate date) {
        ZoneId zone = userTimezoneProvider.get();

        Instant from = date.atStartOfDay(zone).toInstant();
        Instant until = date.plusDays(1).atStartOfDay(zone).toInstant();

        DailyNutritionProjection dailyNutrition = mealEntryItemRepository.getDailyNutrition(
                userIdSupplier.get(), from, until
        );

        return new DailyNutritionResponseDto(
                date,
                dailyNutrition.getKcal().setScale(2, RoundingMode.HALF_UP),
                dailyNutrition.getCarbs().setScale(2, RoundingMode.HALF_UP),
                dailyNutrition.getProtein().setScale(2, RoundingMode.HALF_UP),
                dailyNutrition.getFat().setScale(2, RoundingMode.HALF_UP)
        );
    }

}
