package team.foodlog.backend.service.photo;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import team.foodlog.backend.dto.meal.entry.CreateMealEntryPhotoRequestDto;
import team.foodlog.backend.dto.meal.entry.CreateMealEntryRequestDto;
import team.foodlog.backend.exception.InvalidPhotoException;
import team.foodlog.backend.model.enums.MealEntryPhotoSlot;

@Component
@RequiredArgsConstructor
public class UploadedPhotoValidator {

    private static final long MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024;

    private final PhotoStorage photoStorage;

    public Map<MealEntryPhotoSlot, UploadedPhoto> validate(
            CreateMealEntryRequestDto request, Long userId
    ) {
        Set<MealEntryPhotoSlot> slots = EnumSet.noneOf(MealEntryPhotoSlot.class);
        Set<String> storageKeys = new HashSet<>();

        Map<MealEntryPhotoSlot, UploadedPhoto> uploadedPhotos = new EnumMap<>(
                MealEntryPhotoSlot.class
        );

        for (CreateMealEntryPhotoRequestDto photo : request.photos()) {
            if (!slots.add(photo.slot())) {
                throw new InvalidPhotoException("Each photo slot must be provided exactly once");
            }

            UploadedPhoto uploadedPhoto = photoStorage.verifyUploadedPhoto(
                    photo.publicId(), photo.version(), photo.signature(), userId
            );

            if (uploadedPhoto == null || isBlank(uploadedPhoto.storageKey())
                    || uploadedPhoto.format() == null) {
                throw new InvalidPhotoException("Uploaded photo information is invalid");
            }

            if (!storageKeys.add(uploadedPhoto.storageKey())) {
                throw new InvalidPhotoException("Photo storage keys must be different");
            }

            if (uploadedPhoto.sizeBytes() <= 0) {
                throw new InvalidPhotoException("Photo is empty");
            }

            if (uploadedPhoto.sizeBytes() > MAX_FILE_SIZE_BYTES) {
                throw new InvalidPhotoException("Photo exceeds 10MB");
            }

            uploadedPhotos.put(photo.slot(), uploadedPhoto);
        }

        if (slots.size() != MealEntryPhotoSlot.values().length) {
            throw new InvalidPhotoException("Both photo slots are required");
        }

        return uploadedPhotos;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
