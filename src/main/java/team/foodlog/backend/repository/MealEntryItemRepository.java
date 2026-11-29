package team.foodlog.backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import team.foodlog.backend.model.MealEntryItem;

public interface MealEntryItemRepository extends JpaRepository<MealEntryItem, Long> {

    List<MealEntryItem> findAllByMealEntryId(Long mealEntryId);

    @Query(value = """
            SELECT mei.*
            FROM meal_entry_items mei
            JOIN meal_entries me ON me.id = mei.meal_entry_id
            WHERE mei.id = :itemId
              AND mei.meal_entry_id = :mealEntryId
              AND me.user_id = :userId
            """, nativeQuery = true)
    Optional<MealEntryItem> findForUser(Long itemId, Long mealEntryId, Long userId);
}
