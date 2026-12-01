package team.foodlog.backend.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import team.foodlog.backend.model.MealEntryItem;
import team.foodlog.backend.model.enums.MealItemFetchingStatus;

@Repository
public interface MealEntryItemRepository extends JpaRepository<MealEntryItem, Long> {

    List<MealEntryItem> findAllByMealEntryId(Long mealEntryId);

    @Query(value = """
            SELECT mei
            FROM MealEntryItem mei, MealEntry me
            WHERE mei.id = :itemId
              AND mei.mealEntryId = me.id
              AND me.id = :mealEntryId
              AND me.userId = :userId
            """)
    Optional<MealEntryItem> findForUser(Long itemId, Long mealEntryId, Long userId);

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
}
