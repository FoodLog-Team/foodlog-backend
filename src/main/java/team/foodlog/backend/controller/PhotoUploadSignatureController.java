package team.foodlog.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import team.foodlog.backend.dto.photo.PhotoUploadSignatureResponseDto;
import team.foodlog.backend.service.meal.MealEntryPhotoService;

@Tag(
        name = "Photos",
        description = "Endpoints for direct photo uploads."
)
@RestController
@RequestMapping("/photos")
@RequiredArgsConstructor
public class PhotoUploadSignatureController {

    private final MealEntryPhotoService service;

    @Operation(
            summary = "Get photo upload signatures",
            description = "Returns upload signatures for two meal photos."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Upload signatures generated."),
            @ApiResponse(responseCode = "401", description = "Authentication is required.")
    })
    @PostMapping("/upload-signatures")
    public PhotoUploadSignatureResponseDto createUploadSignatures() {
        return service.createUploadSignatures();
    }
}
