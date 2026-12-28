package team.foodlog.backend.service.meal;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.foodlog.backend.dto.meal.item.CreateMealEntryItemRequestDto;
import team.foodlog.backend.dto.meal.item.MealEntryItemNutritionInfoRequestedResponseDto;
import team.foodlog.backend.dto.meal.item.MealEntryItemResponseDto;
import team.foodlog.backend.dto.meal.item.PersistMealEntryItemCommand;
import team.foodlog.backend.dto.meal.item.UpdateMealEntryItemNameRequestDto;
import team.foodlog.backend.dto.meal.item.UpdateMealEntryItemNutritionRequestDto;
import team.foodlog.backend.dto.meal.item.UpdateMealEntryItemWeightRequestDto;
import team.foodlog.backend.exception.EntityNotFoundException;
import team.foodlog.backend.exception.MealEntryItemNotReadyException;
import team.foodlog.backend.exception.MealEntryNotReadyException;
import team.foodlog.backend.mapper.MealEntryItemMapper;
import team.foodlog.backend.model.MealEntry;
import team.foodlog.backend.model.MealEntryItem;
import team.foodlog.backend.model.enums.MealAnalysisStatus;
import team.foodlog.backend.model.enums.MealEntryProcessingError;
import team.foodlog.backend.model.enums.MealItemFetchingStatus;
import team.foodlog.backend.repository.MealEntryItemRepository;
import team.foodlog.backend.security.jwt.AuthenticatedUserIdSupplier;
import team.foodlog.backend.service.nutrition.calculator.NutritionInfo;
import team.foodlog.backend.service.nutrition.provider.NutritionInfoRequestedEventPublisher;

@Service
@RequiredArgsConstructor
public class MealEntryItemService {

    private final MealEntryItemRepository mealEntryItemRepository;

    private final MealEntryService mealEntryService;

    private final MealEntryItemMapper mealEntryItemMapper;

    private final NutritionInfoRequestedEventPublisher eventPublisher;

    private final AuthenticatedUserIdSupplier userIdSupplier;

    private final Clock clock;

    @Transactional
    public void persist(PersistMealEntryItemCommand command) {
        Objects.requireNonNull(command);

        Long userId = Objects.requireNonNull(command.userId());
        Long mealEntryId = Objects.requireNonNull(command.mealEntryId());
        Long mealEntryItemId = Objects.requireNonNull(command.mealEntryItemId());
        String name = Objects.requireNonNull(command.name());
        BigDecimal weight = Objects.requireNonNull(command.weight());

        mealEntryService.lockForUpdate(mealEntryId, userId);

        MealEntryItem mealEntryItem = findMealEntryItemForUpdate(
                mealEntryId, mealEntryItemId, userId
        );

        mealEntryItem
                .setName(name)
                .setGrams(weight);

        if (command.nutritionInfo() != null) {
            NutritionInfo nutritionInfo = command.nutritionInfo();

            mealEntryItem
                    .setKcalPer100g(nutritionInfo.kcal())
                    .setCarbsPer100g(nutritionInfo.carbs())
                    .setProteinPer100g(nutritionInfo.protein())
                    .setFatPer100g(nutritionInfo.fat());
            updateStatus(mealEntryItem, MealItemFetchingStatus.COMPLETED);
        } else {
            updateStatus(mealEntryItem, MealItemFetchingStatus.FAILED);
        }
    }

    @Transactional
    public MealEntryItemNutritionInfoRequestedResponseDto create(
            Long mealEntryId, CreateMealEntryItemRequestDto requestDto
    ) {
        Long userId = userIdSupplier.get();

        MealEntry mealEntry = mealEntryService.findMealEntryForUpdate(
                mealEntryId, userId
        );

        MealEntryProcessingError processingError = mealEntry.getProcessingError();
        MealAnalysisStatus analysisStatus = mealEntry.getAnalysisStatus();

        boolean isNotReady =
                analysisStatus == MealAnalysisStatus.PENDING
                        || analysisStatus == MealAnalysisStatus.PROCESSING
                        || (processingError != null
                        && processingError != MealEntryProcessingError.NUTRITION_FETCHING_FAILED);

        if (isNotReady) {
            throw new MealEntryNotReadyException("Cannot create meal entry item right now");
        }

        mealEntryService.markProcessing(mealEntryId, userId);

        MealEntryItem mealEntryItem = new MealEntryItem(mealEntryId)
                    .setName(requestDto.name())
                    .setGrams(requestDto.weight());

        updateStatus(mealEntryItem, MealItemFetchingStatus.PENDING);

        mealEntryItemRepository.save(mealEntryItem);

        eventPublisher.publish(
                requestDto.name(), requestDto.weight(),
                userId, mealEntryId, mealEntryItem.getId()
        );

        return new MealEntryItemNutritionInfoRequestedResponseDto(
                mealEntryItem.getId(),
                MealItemFetchingStatus.PENDING,
                Instant.now(clock)
        );
    }

    @Transactional
    public MealEntryItemNutritionInfoRequestedResponseDto updateName(
            Long mealEntryId, Long mealEntryItemId,
            UpdateMealEntryItemNameRequestDto requestDto
    ) {
        Long userId = userIdSupplier.get();
        String newName = requestDto.name().strip();

        mealEntryService.lockForUpdate(mealEntryId, userId);

        MealEntryItem mealEntryItem = findMealEntryItemForUpdate(
                mealEntryId, mealEntryItemId, userId
        );

        if (mealEntryItem.getName().equalsIgnoreCase(newName)) {
            return new MealEntryItemNutritionInfoRequestedResponseDto(
                    mealEntryItemId,
                    mealEntryItem.getStatus(),
                    mealEntryItem.getStatusChangedAt()
            );
        }

        mealEntryService.markProcessing(mealEntryId, userId);
        mealEntryItem.setName(newName);
        updateStatus(mealEntryItem, MealItemFetchingStatus.PENDING);

        eventPublisher.publish(
                newName, mealEntryItem.getGrams(),
                userId, mealEntryId, mealEntryItemId
        );

        return new MealEntryItemNutritionInfoRequestedResponseDto(
                mealEntryItemId,
                MealItemFetchingStatus.PENDING,
                mealEntryItem.getStatusChangedAt()
        );
    }

    @Transactional
    public MealEntryItemResponseDto updateWeight(
            Long mealEntryId, Long mealEntryItemId,
            UpdateMealEntryItemWeightRequestDto requestDto
    ) {
        MealEntryItem mealEntryItem = findMealEntryItemForUpdate(
                mealEntryId, mealEntryItemId, userIdSupplier.get()
        );

        mealEntryItem.setGrams(requestDto.weight());

        return mealEntryItemMapper.toResponse(mealEntryItem);
    }

    @Transactional
    public MealEntryItemResponseDto updateNutrition(
            Long mealEntryId, Long mealEntryItemId,
            UpdateMealEntryItemNutritionRequestDto requestDto
    ) {
        MealEntryItem mealEntryItem = findMealEntryItemForUpdate(
                mealEntryId, mealEntryItemId, userIdSupplier.get()
        );

        mealEntryItemMapper.updateNutrition(requestDto, mealEntryItem);

        return mealEntryItemMapper.toResponse(mealEntryItem);
    }

    @Transactional
    public void deleteById(Long mealEntryId, Long mealEntryItemId) {
        Long userId = userIdSupplier.get();

        mealEntryService.lockForUpdate(mealEntryId, userId);

        MealEntryItem mealEntryItem =
                findMealEntryItemForUpdate(mealEntryId, mealEntryItemId, userId);

        if (mealEntryItem.getStatus() == MealItemFetchingStatus.PENDING) {
            throw new MealEntryItemNotReadyException("Meal entry item is still pending");
        }

        mealEntryItemRepository.delete(mealEntryItem);

        mealEntryService.updateAnalysisStatus(mealEntryId, userId);

    }

    private MealEntryItem findMealEntryItemForUpdate(
            Long mealEntryId, Long mealEntryItemId, Long userId
    ) {
        return mealEntryItemRepository
                .findForUserForUpdate(mealEntryItemId, mealEntryId, userId)
                .orElseThrow(
                        () -> new EntityNotFoundException("Meal entry item was not found")
                );
    }

    private void updateStatus(MealEntryItem item, MealItemFetchingStatus status) {
        if (item.getStatus() != status || item.getStatusChangedAt() == null) {
            item.setStatus(status)
                    .setStatusChangedAt(Instant.now(clock));
        }
    }
}
