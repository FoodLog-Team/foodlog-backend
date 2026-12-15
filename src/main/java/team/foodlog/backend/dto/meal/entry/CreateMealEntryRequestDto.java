package team.foodlog.backend.dto.meal.entry;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import team.foodlog.backend.model.enums.PlateSize;
import team.foodlog.backend.model.enums.PlateType;

public record CreateMealEntryRequestDto(

        @NotNull
        @Size(min = 2, max = 2)
        List<@NotNull @Valid CreateMealEntryPhotoRequestDto> photos,

        @NotNull
        PlateSize plateSize,

        @NotNull
        PlateType plateType

) {}
