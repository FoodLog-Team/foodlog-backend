package team.foodlog.backend.service.meal;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.foodlog.backend.dto.meal.photo.MealEntryPhotoResponseDto;
import team.foodlog.backend.dto.photo.PhotoUploadSignatureResponseDto;
import team.foodlog.backend.exception.EntityNotFoundException;
import team.foodlog.backend.model.MealEntryPhoto;
import team.foodlog.backend.model.enums.MealEntryPhotoSlot;
import team.foodlog.backend.repository.MealEntryPhotoRepository;
import team.foodlog.backend.security.jwt.AuthenticatedUserIdSupplier;
import team.foodlog.backend.service.photo.PhotoStorage;
import team.foodlog.backend.service.photo.UploadedPhoto;

@Service
@RequiredArgsConstructor
public class MealEntryPhotoService {

    private final MealEntryPhotoRepository mealEntryPhotoRepository;

    private final PhotoStorage photoStorage;

    private final AuthenticatedUserIdSupplier userIdSupplier;

    public PhotoUploadSignatureResponseDto createUploadSignatures() {
        return photoStorage.createUploadSignatures(userIdSupplier.get());
    }

    @Transactional
    public MealEntryPhotoResponseDto registerUploadedPhoto(
            Long mealEntryId, MealEntryPhotoSlot slot, UploadedPhoto uploadedPhoto
    ) {
        MealEntryPhoto mealEntryPhoto = new MealEntryPhoto(
                mealEntryId, slot, uploadedPhoto.storageKey(), uploadedPhoto.format(),
                uploadedPhoto.sizeBytes()
        );

        mealEntryPhotoRepository.save(mealEntryPhoto);

        Long mealEntryPhotoId = mealEntryPhoto.getId();

        return new MealEntryPhotoResponseDto(
                mealEntryPhotoId,
                photoStorage.getUrl(uploadedPhoto.storageKey()),
                uploadedPhoto.format(), slot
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
                photoStorage.getUrl(mealEntryPhoto.getStorageKey()),
                mealEntryPhoto.getFormat(), mealEntryPhoto.getSlot()
        );
    }

    @Transactional
    public void deleteAll(List<String> photoPaths) {
        photoPaths.forEach(photoStorage::delete);
    }
}
