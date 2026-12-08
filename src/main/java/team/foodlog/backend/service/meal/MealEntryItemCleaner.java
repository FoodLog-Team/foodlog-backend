package team.foodlog.backend.service.meal;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import team.foodlog.backend.model.MealEntryItem;
import team.foodlog.backend.model.enums.MealItemFetchingStatus;
import team.foodlog.backend.repository.MealEntryItemRepository;
import team.foodlog.backend.repository.MealEntryRepository;

@Component
@RequiredArgsConstructor
public class MealEntryItemCleaner {

    private static final Duration PENDING_TIMEOUT = Duration.ofMinutes(1);

    private final MealEntryRepository mealEntryRepository;

    private final MealEntryItemRepository mealEntryItemRepository;

    private final Clock clock;

    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void failStuckMealEntryItems() {
        Instant cutoff = Instant.now(clock).minus(PENDING_TIMEOUT);
        List<Long> mealEntryIds = mealEntryItemRepository.findMealEntryIdsWithStuckItems(
                MealItemFetchingStatus.PENDING, cutoff
        );

        for (Long mealEntryId : mealEntryIds) {
            if (mealEntryRepository.findForUpdate(mealEntryId).isEmpty()) {
                continue;
            }

            List<Long> itemIds = mealEntryItemRepository.findStuckItemIds(
                    mealEntryId, MealItemFetchingStatus.PENDING, cutoff
            );
            for (Long itemId : itemIds) {
                mealEntryItemRepository.findForUpdate(itemId, mealEntryId)
                        .ifPresent(item -> failIfStillStuck(item, cutoff));
            }
        }
    }

    private void failIfStillStuck(MealEntryItem item, Instant cutoff) {
        if (item.getStatus() == MealItemFetchingStatus.PENDING
                && item.getStatusChangedAt().isBefore(cutoff)) {
            item.setStatus(MealItemFetchingStatus.FAILED)
                    .setStatusChangedAt(Instant.now(clock));
        }
    }

}
