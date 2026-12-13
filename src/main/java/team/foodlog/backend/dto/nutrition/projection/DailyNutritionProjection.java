package team.foodlog.backend.dto.nutrition.projection;

import java.math.BigDecimal;

public interface DailyNutritionProjection {

    BigDecimal getKcal();

    BigDecimal getCarbs();

    BigDecimal getProtein();

    BigDecimal getFat();

}
