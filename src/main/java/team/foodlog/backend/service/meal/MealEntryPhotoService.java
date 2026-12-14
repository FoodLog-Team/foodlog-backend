package team.foodlog.backend.service.meal;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import team.foodlog.backend.dto.meal.photo.MealEntryPhotoResponseDto;
import team.foodlog.backend.exception.EntityNotFoundException;
import team.foodlog.backend.model.MealEntryPhoto;
import team.foodlog.backend.model.enums.MealEntryPhotoSlot;
import team.foodlog.backend.model.enums.PhotoFormat;
import team.foodlog.backend.repository.MealEntryPhotoRepository;
import team.foodlog.backend.security.jwt.AuthenticatedUserIdSupplier;
import team.foodlog.backend.service.photo.PhotoFormatDetector;
import team.foodlog.backend.service.photo.PhotoStorage;
import team.foodlog.backend.service.photo.StoredPhoto;

@Service
@RequiredArgsConstructor
@Slf4j
public class MealEntryPhotoService {

    private static final String PHOTOS_ENDPOINT_PATH = "api/photos/";

    private final MealEntryPhotoRepository mealEntryPhotoRepository;

    private final PhotoStorage photoStorage;

    private final PhotoFormatDetector photoFormatDetector;

    private final AuthenticatedUserIdSupplier userIdSupplier;

    @Transactional
    public MealEntryPhotoResponseDto save(
            Long mealEntryId, MultipartFile photo, MealEntryPhotoSlot slot
    ) {
        PhotoFormat format = photoFormatDetector.detect(photo);
        StoredPhoto storedPhoto = photoStorage.store(photo, mealEntryId, format);

        registerRollbackCleanup(storedPhoto.storageKey());

        MealEntryPhoto mealEntryPhoto = new MealEntryPhoto(
                mealEntryId, slot, storedPhoto.storageKey(), format, photo.getSize()
        );

        mealEntryPhotoRepository.save(mealEntryPhoto);

        Long mealEntryPhotoId = mealEntryPhoto.getId();

        return new MealEntryPhotoResponseDto(
                mealEntryPhotoId,
                parseUrl(storedPhoto.url(), mealEntryPhotoId),
                format, slot
        );
    }

    @Transactional(readOnly = true)
    public MealEntryPhotoResponseDto getById(Long id, Long mealEntryId) {
        Long userId = userIdSupplier.get();

        MealEntryPhoto mealEntryPhoto = mealEntryPhotoRepository
                .findForUser(id, mealEntryId, userId)
                .orElseThrow(
                        () -> new EntityNotFoundException("Meal entry photo was not found")
                );

        Long mealEntryPhotoId = mealEntryPhoto.getId();

        return new MealEntryPhotoResponseDto(
                mealEntryPhotoId,
                parseUrl(photoStorage.getUrl(mealEntryPhoto.getStorageKey()), mealEntryPhotoId),
                mealEntryPhoto.getFormat(), mealEntryPhoto.getSlot()
        );
    }

    @Transactional
    public void deleteAll(List<String> photoPaths) {
        photoPaths.forEach(photoStorage::delete);
    }

    private void registerRollbackCleanup(String storageKey) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status != STATUS_ROLLED_BACK) {
                            return;
                        }

                        try {
                            photoStorage.delete(storageKey);
                        } catch (RuntimeException e) {
                            log.error(
                                    "Failed to cleanup photo after transaction rollback: {}",
                                    storageKey,
                                    e
                            );
                        }
                    }
                }
        );
    }

    private String parseUrl(String url, Long mealEntryPhotoId) {
        if (url == null) {
            return PHOTOS_ENDPOINT_PATH + mealEntryPhotoId;
        }

        return url;
    }
}
