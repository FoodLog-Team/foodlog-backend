package team.foodlog.backend.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import team.foodlog.backend.model.MealEntry;

@Repository
public interface MealEntryRepository extends JpaRepository<MealEntry, Long> {

    boolean existsByIdAndUserId(Long id, Long userId);

    @Query(value = """
            SELECT me
            FROM MealEntry me
            WHERE me.id = :id
              AND me.userId = :userId
            """)
    Optional<MealEntry> findForUser(Long id, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = """
            SELECT me
            FROM MealEntry me
            WHERE me.id = :id
              AND me.userId = :userId
            """)
    Optional<MealEntry> findForUserForUpdate(Long id, Long userId);

}
