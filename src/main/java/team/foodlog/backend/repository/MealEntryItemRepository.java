package team.foodlog.backend.repository;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import team.foodlog.backend.dto.nutrition.projection.DailyNutritionProjection;
import team.foodlog.backend.model.MealEntryItem;
import team.foodlog.backend.model.enums.MealItemFetchingStatus;

@Repository
public interface MealEntryItemRepository extends JpaRepository<MealEntryItem, Long> {

    List<MealEntryItem> findAllByMealEntryId(Long mealEntryId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = """
            SELECT mei
            FROM MealEntryItem mei, MealEntry me
            WHERE mei.id = :itemId
              AND mei.mealEntryId = me.id
              AND me.id = :mealEntryId
              AND me.userId = :userId
            """)
    Optional<MealEntryItem> findForUserForUpdate(Long itemId, Long mealEntryId, Long userId);

    boolean existsByMealEntryIdAndStatus(Long id, MealItemFetchingStatus status);

    @Query(value = """
            SELECT DISTINCT mei.mealEntryId
            FROM MealEntryItem mei
            WHERE mei.status = :status
              AND mei.statusChangedAt < :changedAt
            """)
    List<Long> findMealEntryIdsWithStuckItems(
            MealItemFetchingStatus status, Instant changedAt
    );

    @Query(value = """
            SELECT mei.id
            FROM MealEntryItem mei
            WHERE mei.mealEntryId = :mealEntryId
              AND mei.status = :status
              AND mei.statusChangedAt < :changedAt
            """)
    List<Long> findStuckItemIds(
            Long mealEntryId, MealItemFetchingStatus status, Instant changedAt
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = """
            SELECT mei
            FROM MealEntryItem mei
            WHERE mei.id = :itemId
              AND mei.mealEntryId = :mealEntryId
            """)
    Optional<MealEntryItem> findForUpdate(Long itemId, Long mealEntryId);

    @Query(value = """
            SELECT
                 COALESCE(SUM(i.grams * i.kcalPer100g / 100), 0) AS kcal,
                 COALESCE(SUM(i.grams * i.carbsPer100g / 100), 0) AS carbs,
                 COALESCE(SUM(i.grams * i.proteinPer100g / 100), 0) AS protein,
                 COALESCE(SUM(i.grams * i.fatPer100g / 100), 0) AS fat
            FROM MealEntryItem i
            JOIN MealEntry m ON m.id = i.mealEntryId
            WHERE m.userId = :userId
              AND m.createdAt >= :from
              AND m.createdAt < :until
              AND i.status = 'COMPLETED'
            """)
    DailyNutritionProjection getDailyNutrition(Long userId, Instant from, Instant until);
}
