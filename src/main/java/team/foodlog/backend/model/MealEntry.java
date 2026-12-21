package team.foodlog.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.CreationTimestamp;
import team.foodlog.backend.model.enums.AiConfidence;
import team.foodlog.backend.model.enums.MealAnalysisStatus;
import team.foodlog.backend.model.enums.MealEntryProcessingError;
import team.foodlog.backend.model.enums.PlateSize;
import team.foodlog.backend.model.enums.PlateType;

@Entity
@Accessors(chain = true)
@Getter
@Setter
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "meal_entries")
public class MealEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "user_id", nullable = false)
    @NonNull
    @Setter(AccessLevel.NONE)
    private Long userId;

    @Column(name = "name", nullable = false)
    private String name = "Not available";

    @Enumerated(EnumType.STRING)
    @Column(name = "plate_size", nullable = false, length = 32)
    private PlateSize plateSize = PlateSize.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(name = "plate_type", nullable = false, length = 32)
    private PlateType plateType = PlateType.DINNER_PLATE;

    @Enumerated(EnumType.STRING)
    @Column(name = "analysis_status", nullable = false, length = 32)
    private MealAnalysisStatus analysisStatus = MealAnalysisStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "ai_confidence", nullable = false, length = 32)
    private AiConfidence aiConfidence = AiConfidence.UNKNOWN;

    @Enumerated(EnumType.STRING)
    @Column(name = "processing_error", length = 32)
    private MealEntryProcessingError processingError;

    @Column(name = "status_changed_at", nullable = false)
    private Instant statusChangedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    @Setter(AccessLevel.NONE)
    private Instant createdAt;

}
