package team.foodlog.backend.service.nutrition.profile;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.foodlog.backend.dto.nutrition.profile.UpdateUserNutritionProfileRequestDto;
import team.foodlog.backend.dto.nutrition.profile.UserNutritionProfileDto;
import team.foodlog.backend.dto.nutrition.profile.UserNutritionProfileResponseDto;
import team.foodlog.backend.exception.EntityNotFoundException;
import team.foodlog.backend.exception.UserNutritionProfileAlreadyCreatedException;
import team.foodlog.backend.mapper.UserNutritionProfileMapper;
import team.foodlog.backend.model.UserNutritionProfile;
import team.foodlog.backend.model.enums.ActivityLevel;
import team.foodlog.backend.model.enums.Sex;
import team.foodlog.backend.model.enums.WeightGoal;
import team.foodlog.backend.repository.UserNutritionProfileRepository;
import team.foodlog.backend.security.jwt.AuthenticatedUserIdSupplier;
import team.foodlog.backend.service.nutrition.target.NutritionTargetSynchronizator;

@Service
@RequiredArgsConstructor
public class UserNutritionProfileService {

    private final UserNutritionProfileRepository userNutritionProfileRepository;

    private final UserNutritionProfileMapper userNutritionProfileMapper;

    private final AuthenticatedUserIdSupplier userIdSupplier;

    private final NutritionTargetSynchronizator nutritionTargetSynchronizator;

    private final Clock clock;

    @Transactional
    public void createDefault(Long userId) {
        if (userNutritionProfileRepository.existsById(userId)) {
            throw new UserNutritionProfileAlreadyCreatedException("Profile is already created");
        }

        UserNutritionProfile userNutritionProfile = new UserNutritionProfile(userId)
                .setDateOfBirth(LocalDate.now(clock).minusYears(25))
                .setSex(Sex.MALE)
                .setHeight(170)
                .setWeight(BigDecimal.valueOf(70))
                .setActivityLevel(ActivityLevel.SEDENTARY)
                .setWeightGoal(WeightGoal.MAINTAIN_WEIGHT)
                .setDefault(true);

        userNutritionProfileRepository.saveAndFlush(userNutritionProfile);

        nutritionTargetSynchronizator.synchronize(
                userNutritionProfileMapper.toDto(userNutritionProfile),
                userId
        );
    }

    @Transactional(readOnly = true)
    public UserNutritionProfileResponseDto getProfile() {
        return userNutritionProfileMapper.toResponseDto(
                getUserNutritionProfile()
        );
    }

    @Transactional
    public UserNutritionProfileResponseDto update(UpdateUserNutritionProfileRequestDto requestDto) {
        UserNutritionProfile userNutritionProfile = getUserNutritionProfile();

        userNutritionProfileMapper.update(requestDto, userNutritionProfile);
        userNutritionProfile.setDefault(false);

        nutritionTargetSynchronizator.synchronize(
                userNutritionProfileMapper.toDto(userNutritionProfile),
                userNutritionProfile.getUserId()
        );

        return userNutritionProfileMapper.toResponseDto(userNutritionProfile);
    }

    @Transactional(readOnly = true)
    public UserNutritionProfileDto getProfileDto() {
        return userNutritionProfileMapper.toDto(getUserNutritionProfile());
    }

    private UserNutritionProfile getUserNutritionProfile() {
        return userNutritionProfileRepository
                .findById(userIdSupplier.get())
                .orElseThrow(
                        () -> new EntityNotFoundException(
                                "Profile was not found")
                );
    }

}
