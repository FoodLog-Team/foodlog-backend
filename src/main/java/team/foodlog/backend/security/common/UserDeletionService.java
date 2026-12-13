package team.foodlog.backend.security.common;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import team.foodlog.backend.repository.UserRepository;
import team.foodlog.backend.security.jwt.AuthenticatedUserIdSupplier;
import team.foodlog.backend.security.refresh.RefreshTokenService;
import team.foodlog.backend.service.photo.PhotosDeletionRequestedEventPublisher;

@Component
@RequiredArgsConstructor
public class UserDeletionService {

    private final UserRepository userRepository;

    private final RefreshTokenService refreshTokenService;

    private final PhotosDeletionRequestedEventPublisher eventPublisher;

    private final AuthenticatedUserIdSupplier userIdSupplier;

    @Transactional
    public void delete() {
        Long userId = userIdSupplier.get();

        refreshTokenService.revokeAll(userId);
        eventPublisher.publish(userId);
        userRepository.deleteById(userId);
    }

}
