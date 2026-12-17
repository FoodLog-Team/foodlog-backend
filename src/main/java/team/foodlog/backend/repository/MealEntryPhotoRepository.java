package team.foodlog.backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import team.foodlog.backend.model.MealEntryPhoto;

@Repository
public interface MealEntryPhotoRepository extends JpaRepository<MealEntryPhoto, Long> {

    @Query(value = """
            SELECT mep.storageKey
            FROM MealEntryPhoto mep
            JOIN MealEntry me ON me.id = mep.mealEntryId
            WHERE me.userId = :userId
            """)
    List<String> findPathsByUserId(Long userId);

    @Query(value = """
            SELECT mep.storageKey
            FROM MealEntryPhoto mep
            JOIN MealEntry me ON me.id = mep.mealEntryId
            WHERE me.id = :mealEntryId
              AND me.userId = :userId
            """)
    List<String> findPathsByUserIdAndMealEntryId(Long userId, Long mealEntryId);

    @Query(value = """
            SELECT mep
            FROM MealEntryPhoto mep
            JOIN MealEntry me ON me.id = mep.mealEntryId
            WHERE mep.id = :id
              AND me.id = :mealEntryId
              AND me.userId = :userId
            """)
    Optional<MealEntryPhoto> findForUser(Long id, Long mealEntryId, Long userId);
}
