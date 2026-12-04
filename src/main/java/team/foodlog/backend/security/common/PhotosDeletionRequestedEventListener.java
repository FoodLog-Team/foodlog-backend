package team.foodlog.backend.security.common;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import team.foodlog.backend.service.meal.MealEntryPhotoService;

@Component
@RequiredArgsConstructor
public class PhotosDeletionRequestedEventListener {

    private final MealEntryPhotoService mealEntryPhotoService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(PhotosDeletionRequestedEvent event) {
        mealEntryPhotoService.deleteAll(event.photoPaths());
    }

}
