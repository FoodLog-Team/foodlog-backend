package team.foodlog.backend.service.user;

import java.time.DateTimeException;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.foodlog.backend.dto.nutrition.profile.UserNutritionProfileResponseDto;
import team.foodlog.backend.dto.nutrition.target.NutritionTargetResponseDto;
import team.foodlog.backend.dto.user.ChangeUserTimezoneRequestDto;
import team.foodlog.backend.dto.user.UserOverviewResponseDto;
import team.foodlog.backend.exception.EntityNotFoundException;
import team.foodlog.backend.exception.InvalidTimezoneException;
import team.foodlog.backend.repository.UserRepository;
import team.foodlog.backend.security.jwt.AuthenticatedUserIdSupplier;
import team.foodlog.backend.security.refresh.RefreshTokenService;
import team.foodlog.backend.service.nutrition.profile.UserNutritionProfileService;
import team.foodlog.backend.service.nutrition.target.NutritionTargetService;
import team.foodlog.backend.service.photo.PhotosDeletionRequestedEventPublisher;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    private final RefreshTokenService refreshTokenService;

    private final PhotosDeletionRequestedEventPublisher eventPublisher;

    private final UserNutritionProfileService userNutritionProfileService;

    private final NutritionTargetService nutritionTargetService;

    private final AuthenticatedUserIdSupplier userIdSupplier;

    @Transactional(readOnly = true)
    public UserOverviewResponseDto getOverview() {
        Long userId = userIdSupplier.get();
        String email = userRepository.getEmailById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User doesn't exist"));

        UserNutritionProfileResponseDto profile =
                userNutritionProfileService.getProfile();

        NutritionTargetResponseDto nutritionTarget =
                    nutritionTargetService.getCurrentNutritionTarget();

        return new UserOverviewResponseDto(email, profile, nutritionTarget);
    }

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
