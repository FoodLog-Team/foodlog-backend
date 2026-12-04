package team.foodlog.backend.security.common;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import team.foodlog.backend.repository.MealEntryPhotoRepository;

@Component
@RequiredArgsConstructor
public class PhotosDeletionRequestedEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    private final MealEntryPhotoRepository mealEntryPhotoRepository;

    public void publish(Long userId) {
        eventPublisher.publishEvent(
                mealEntryPhotoRepository.findPathsByUserId(userId)
        );
    }

}
