package team.foodlog.backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import team.foodlog.backend.model.MealEntryPhoto;

@Repository
public interface MealEntryPhotoRepository extends JpaRepository<MealEntryPhoto, Long> {

    @Query("""
            SELECT mep.storageKey
            FROM MealEntryPhoto mep
            WHERE mep.mealEntry.userId = :userId
            """)
    List<String> findPathsByUserId(Long userId);

}
