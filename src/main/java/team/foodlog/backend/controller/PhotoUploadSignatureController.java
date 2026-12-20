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
            description = """
                    Returns two signed Cloudinary upload parameter sets for the authenticated
                    user. The client uploads each image directly to Cloudinary using the
                    returned cloudName, apiKey, publicId, timestamp, and signature, then sends
                    the uploaded resource's publicId, version, response signature, and photo
                    slot to POST /meals. The API secret is never returned to the client.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Two signed Cloudinary upload parameter sets generated."
            ),
            @ApiResponse(responseCode = "401", description = "Authentication is required.")
    })
    @PostMapping("/upload-signatures")
    public PhotoUploadSignatureResponseDto createUploadSignatures() {
        return service.createUploadSignatures();
    }
}
