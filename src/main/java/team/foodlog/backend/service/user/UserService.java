package team.foodlog.backend.service.user;

import java.time.DateTimeException;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.foodlog.backend.dto.auth.ChangeUserTimezoneRequestDto;
import team.foodlog.backend.exception.EntityNotFoundException;
import team.foodlog.backend.exception.InvalidTimezoneException;
import team.foodlog.backend.repository.UserRepository;
import team.foodlog.backend.security.jwt.AuthenticatedUserIdSupplier;
import team.foodlog.backend.security.refresh.RefreshTokenService;
import team.foodlog.backend.service.photo.PhotosDeletionRequestedEventPublisher;

@Service
@RequiredArgsConstructor
public class UserService {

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

    @Transactional
    public void changeTimezone(ChangeUserTimezoneRequestDto requestDto) {
        userRepository.findById(userIdSupplier.get())
                .orElseThrow(
                        () -> new EntityNotFoundException("User was not found")
                )
                .setTimezone(parseTimezone(requestDto.timezone()).getId());
    }

    private ZoneId parseTimezone(String timezone) {
        try {
            return ZoneId.of(timezone);
        } catch (DateTimeException e) {
            throw new InvalidTimezoneException("Invalid timezone: " + timezone);
        }
    }
}
