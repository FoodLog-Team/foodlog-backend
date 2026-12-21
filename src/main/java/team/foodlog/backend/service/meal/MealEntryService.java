package team.foodlog.backend.service.meal;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.foodlog.backend.dto.meal.entry.CreateMealEntryPhotoRequestDto;
import team.foodlog.backend.dto.meal.entry.CreateMealEntryRequestDto;
import team.foodlog.backend.dto.meal.entry.MealEntryCreatedResponseDto;
import team.foodlog.backend.dto.meal.entry.MealEntryResponseDto;
import team.foodlog.backend.dto.meal.item.MealEntryItemResponseDto;
import team.foodlog.backend.dto.meal.photo.MealEntryPhotoResponseDto;
import team.foodlog.backend.exception.EntityNotFoundException;
import team.foodlog.backend.mapper.MealEntryItemMapper;
import team.foodlog.backend.model.MealEntry;
import team.foodlog.backend.model.enums.AiConfidence;
import team.foodlog.backend.model.enums.MealAnalysisStatus;
import team.foodlog.backend.model.enums.MealEntryPhotoSlot;
import team.foodlog.backend.model.enums.MealEntryProcessingError;
import team.foodlog.backend.model.enums.MealItemFetchingStatus;
import team.foodlog.backend.model.enums.PlateSize;
import team.foodlog.backend.model.enums.PlateType;
import team.foodlog.backend.repository.MealEntryRepository;
import team.foodlog.backend.security.jwt.AuthenticatedUserIdSupplier;
import team.foodlog.backend.security.jwt.AuthenticatedUserTimezoneProvider;
import team.foodlog.backend.service.meal.recognition.FoodRecognitionRequestedEvent;
import team.foodlog.backend.service.meal.recognition.FoodRecognitionRequestedEventPublisher;
import team.foodlog.backend.service.nutrition.NutritionCalculator;
import team.foodlog.backend.service.nutrition.calculator.NutritionInfo;
import team.foodlog.backend.service.photo.PhotosDeletionRequestedEventPublisher;
import team.foodlog.backend.service.photo.UploadedPhoto;
import team.foodlog.backend.service.photo.UploadedPhotoValidator;

@Service
@RequiredArgsConstructor
public class MealEntryService {

    private final MealEntryRepository mealEntryRepository;

    private final MealEntryPhotoService mealEntryPhotoService;

    private final UploadedPhotoValidator uploadedPhotoValidator;

    private final AuthenticatedUserIdSupplier userIdSupplier;

    private final FoodRecognitionRequestedEventPublisher recognitionEventPublisher;

    private final PhotosDeletionRequestedEventPublisher photosDeletionEventPublisher;

    private final MealEntryItemMapper mealEntryItemMapper;

    private final AuthenticatedUserTimezoneProvider userTimezoneProvider;

    private final Clock clock;

    @Transactional
    public MealEntryCreatedResponseDto create(CreateMealEntryRequestDto request) {
        Long userId = userIdSupplier.get();

        Map<MealEntryPhotoSlot, UploadedPhoto> uploadedPhotos = uploadedPhotoValidator
                .validate(request, userId);

        List<CreateMealEntryPhotoRequestDto> requestedPhotos = request.photos().stream()
                .sorted(Comparator.comparing(CreateMealEntryPhotoRequestDto::slot))
                .toList();

        PlateSize plateSize = request.plateSize();
        PlateType plateType = request.plateType();

        MealEntry mealEntry = new MealEntry(userId)
                .setPlateSize(plateSize)
                .setPlateType(plateType)
                .setStatusChangedAt(Instant.now(clock));

        mealEntryRepository.save(mealEntry);

        Long mealEntryId = mealEntry.getId();

        List<MealEntryPhotoResponseDto> photos = requestedPhotos.stream()
                .map(photo -> mealEntryPhotoService.registerUploadedPhoto(
                        mealEntryId, photo.slot(), uploadedPhotos.get(photo.slot())))
                .toList();

        recognitionEventPublisher.publish(
                new FoodRecognitionRequestedEvent(
                        mealEntryId, userId,
                        photos.stream().map(MealEntryPhotoResponseDto::id).toList(),
                        plateSize, plateType));

        return new MealEntryCreatedResponseDto(
                mealEntryId,
                MealAnalysisStatus.PENDING,
                photos,
                mealEntry.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public MealEntryResponseDto getById(Long mealEntryId) {
        Long userId = userIdSupplier.get();

        MealEntry mealEntry = findMealEntry(mealEntryId, userId);
        return constructResponseDto(mealEntry);
    }

    @Transactional(readOnly = true)
    public List<MealEntryResponseDto> getByDate(LocalDate date) {
        Long userId = userIdSupplier.get();
        ZoneId zone = userTimezoneProvider.get();

        Instant from = date.atStartOfDay(zone).toInstant();
        Instant until = date.plusDays(1).atStartOfDay(zone).toInstant();

        List<MealEntry> mealEntries = mealEntryRepository.findByUserIdAndDateRange(
                userId, from, until);

        return mealEntries.stream()
                .map(this::constructResponseDto)
                .toList()
                .reversed();
    }

    @Transactional
    public MealEntryResponseDto updateName(Long id, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Missing or blank name");
        }

        Long userId = userIdSupplier.get();

        MealEntry mealEntry = findMealEntryForUpdate(id, userId)
                .setName(name);

        return constructResponseDto(mealEntry);
    }

    @Transactional
    public void updateName(Long id, Long userId, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Missing or blank name");
        }

        findMealEntryForUpdate(id, userId).setName(name);
    }

    @Transactional
    public void updateAiConfidence(Long id, Long userId, AiConfidence aiConfidence) {
        findMealEntryForUpdate(id, userId).setAiConfidence(aiConfidence);
    }

    @Transactional
    public void markProcessing(Long id, Long userId) {
        MealEntry mealEntry = findMealEntryForUpdate(id, userId);
        MealEntryProcessingError processingError = mealEntry.getProcessingError();

        if (processingError != null
                && processingError != MealEntryProcessingError.NUTRITION_FETCHING_FAILED) {
            return;
        }

        updateStatus(mealEntry, MealAnalysisStatus.PROCESSING);
    }

    @Transactional
    public void markFailed(Long id, Long userId, MealEntryProcessingError error) {
        MealEntry mealEntry = findMealEntryForUpdate(id, userId);
        updateStatus(mealEntry, MealAnalysisStatus.FAILED);
        mealEntry.setProcessingError(error);
    }

    @Transactional
    public void updateAnalysisStatus(Long id, Long userId) {
        MealEntry mealEntry = findMealEntryForUpdate(id, userId);
        MealEntryProcessingError error = mealEntry.getProcessingError();

        if (error != null && error != MealEntryProcessingError.NUTRITION_FETCHING_FAILED) {
            return;
        }

        if (mealEntryRepository.existsItemWithStatus(id, MealItemFetchingStatus.PENDING)) {
            updateStatus(mealEntry, MealAnalysisStatus.PROCESSING);
            return;
        }

        if (error == MealEntryProcessingError.NUTRITION_FETCHING_FAILED
                && mealEntryRepository.existsItemWithStatus(id, MealItemFetchingStatus.FAILED)) {
            return;
        }

        updateStatus(mealEntry, MealAnalysisStatus.COMPLETED);
        mealEntry.setProcessingError(null);
    }

    @Transactional
    public void deleteById(Long mealEntryId) {
        if (!mealEntryRepository.existsByIdAndUserId(mealEntryId, userIdSupplier.get())) {
            throw new EntityNotFoundException("Meal entry was not found");
        }

        photosDeletionEventPublisher.publish(userIdSupplier.get(), mealEntryId);

        mealEntryRepository.deleteById(mealEntryId);
    }

    @Transactional
    public void lockForUpdate(Long id, Long userId) {
        findMealEntryForUpdate(id, userId);
    }

    public MealEntry findMealEntryForUpdate(Long id, Long userId) {
        return mealEntryRepository.findForUserForUpdate(id, userId).orElseThrow(
                () -> new EntityNotFoundException("Meal entry was not found"));
    }

    private MealEntry findMealEntry(Long id, Long userId) {
        return mealEntryRepository.findForUser(id, userId).orElseThrow(
                () -> new EntityNotFoundException("Meal entry was not found"));
    }

    private void updateStatus(MealEntry mealEntry, MealAnalysisStatus status) {
        if (mealEntry.getAnalysisStatus() != status) {
            mealEntry.setAnalysisStatus(status)
                    .setStatusChangedAt(Instant.now(clock));
        }
    }

    private MealEntryResponseDto constructResponseDto(MealEntry mealEntry) {
        Long mealEntryId = mealEntry.getId();

        List<MealEntryPhotoResponseDto> photos = mealEntryRepository
                .findPhotoIds(mealEntryId)
                .stream()
                .map(id -> mealEntryPhotoService.getById(id, mealEntryId))
                .toList();

        List<MealEntryItemResponseDto> items = mealEntryRepository
                .findAllItems(mealEntryId)
                .stream()
                .map(mealEntryItemMapper::toResponse)
                .toList();

        BigDecimal totalGrams = items.stream()
                .map(MealEntryItemResponseDto::grams)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<NutritionInfo> nutritions = items.stream()
                .filter(item -> item.status() == MealItemFetchingStatus.COMPLETED)
                .map(MealEntryItemResponseDto::total)
                .toList();

        return new MealEntryResponseDto(
                mealEntryId, mealEntry.getName(), mealEntry.getCreatedAt(),
                mealEntry.getAnalysisStatus(), mealEntry.getProcessingError(),
                photos,
                totalGrams,
                mealEntry.getAiConfidence(),
                NutritionCalculator.calculateTotal(nutritions),
                items
        );
    }
}
