package team.foodlog.backend.properties;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "photo-storage")
@Validated
public record PhotoStorageProperties(

        @NotNull
        PhotoStorageProvider provider,

        Local local,

        Cloudinary cloudinary

) {

    @AssertTrue(message = "Configuration for the selected photo storage provider is incomplete")
    public boolean isSelectedProviderConfigured() {
        if (provider == null) {
            return true;
        }

        return switch (provider) {
            case LOCAL_FILES -> local != null && hasText(local.directory());
            case CLOUDINARY -> cloudinary != null
                    && hasText(cloudinary.cloudName())
                    && hasText(cloudinary.apiKey())
                    && hasText(cloudinary.apiSecret());
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public record Local(

            String directory

    ) {}

    public record Cloudinary(

            String cloudName,

            String apiKey,

            String apiSecret

    ) {}

}
