package team.foodlog.backend.model.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Schema(
        description = """
                Plate size used as a visual scale reference for AI-based food recognition
                and portion weight estimation.

                Each value corresponds to a predefined reference plate diameter:
                - SMALL: 22 cm
                - MEDIUM: 26 cm
                - LARGE: 30 cm
                """
)
@Getter
@RequiredArgsConstructor
public enum PlateSize {

    SMALL(22),

    MEDIUM(26),

    LARGE(30);

    private final int diameterCm;

}
