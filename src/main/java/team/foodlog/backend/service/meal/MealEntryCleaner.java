package team.foodlog.backend.service.meal;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import team.foodlog.backend.model.MealEntry;
import team.foodlog.backend.model.enums.MealAnalysisStatus;
import team.foodlog.backend.model.enums.MealEntryProcessingError;
import team.foodlog.backend.repository.MealEntryRepository;

@Component
@RequiredArgsConstructor
public class MealEntryCleaner {

    private static final Duration PENDING_TIMEOUT = Duration.ofMinutes(5);

    private static final Duration PROCESSING_TIMEOUT = Duration.ofMinutes(1);

    private final MealEntryRepository mealEntryRepository;

    private final Clock clock;

    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void failStuckMealEntries() {
        Instant now = Instant.now(clock);
        failStuckEntries(MealAnalysisStatus.PENDING, now.minus(PENDING_TIMEOUT), now);
        failStuckEntries(MealAnalysisStatus.PROCESSING, now.minus(PROCESSING_TIMEOUT), now);
    }

    private void failStuckEntries(MealAnalysisStatus status, Instant cutoff, Instant now) {
        List<Long> entryIds = mealEntryRepository
                .findIdsByAnalysisStatusAndStatusChangedAtBefore(status, cutoff);

        for (Long entryId : entryIds) {
            mealEntryRepository.findForUpdate(entryId).ifPresent(mealEntry -> {
                if (mealEntry.getAnalysisStatus() == status
                        && mealEntry.getStatusChangedAt().isBefore(cutoff)) {
                    markFailed(mealEntry, now);
                }
            });
        }
    }

    private void markFailed(MealEntry mealEntry, Instant now) {
        mealEntry.setAnalysisStatus(MealAnalysisStatus.FAILED)
                .setProcessingError(MealEntryProcessingError.RECOGNITION_FAILED)
                .setStatusChangedAt(now);
    }

}
