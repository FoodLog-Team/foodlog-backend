package team.foodlog.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import team.foodlog.backend.model.enums.MealEntryPhotoSlot;
import team.foodlog.backend.model.enums.PhotoFormat;

@Entity
@Accessors(chain = true)
@Getter
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "meal_entry_photos")
public class MealEntryPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "meal_entry_id", nullable = false)
    @NonNull
    private Long mealEntryId;

    @Enumerated(EnumType.STRING)
    @Column(name = "slot", nullable = false, length = 32)
    @NonNull
    private MealEntryPhotoSlot slot;

    @Column(name = "storage_key", nullable = false)
    @NonNull
    private String storageKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "format", nullable = false, length = 32)
    @NonNull
    private PhotoFormat format;

    @Column(name = "size_bytes", nullable = false)
    @NonNull
    private Long sizeBytes;

}
