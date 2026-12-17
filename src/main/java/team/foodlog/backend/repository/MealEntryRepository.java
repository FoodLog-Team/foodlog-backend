package team.foodlog.backend.repository;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import team.foodlog.backend.model.MealEntry;
import team.foodlog.backend.model.enums.MealAnalysisStatus;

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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = """
            SELECT me
            FROM MealEntry me
            WHERE me.id = :id
            """)
    Optional<MealEntry> findForUpdate(Long id);

    @Query(value = """
            SELECT me.id
            FROM MealEntry me
            WHERE me.analysisStatus = :status
              AND me.statusChangedAt < :changedAt
            """)
    List<Long> findIdsByAnalysisStatusAndStatusChangedAtBefore(
            MealAnalysisStatus status, Instant changedAt
    );

    @Query(value = """
            SELECT me FROM MealEntry me
            WHERE me.userId = :userId
              AND me.createdAt >= :from AND me.createdAt < :until
            """)
    List<MealEntry> findByUserIdAndDateRange(Long userId, Instant from, Instant until);

    @Query(value = """
            SELECT mep.id
            FROM MealEntryPhoto mep
            WHERE mep.mealEntryId = :mealEntryId
            """)
    List<Long> findPhotoIds(Long mealEntryId);

}
