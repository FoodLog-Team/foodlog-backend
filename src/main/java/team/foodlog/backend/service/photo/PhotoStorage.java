package team.foodlog.backend.service.photo;

import org.springframework.web.multipart.MultipartFile;
import team.foodlog.backend.model.enums.PhotoFormat;

public interface PhotoStorage {

    StoredPhoto store(MultipartFile file, Long mealEntryId, PhotoFormat format);

    String getUrl(String storageKey);

    PhotoContent getContent(String storageKey);

    void delete(String storageKey);

}
