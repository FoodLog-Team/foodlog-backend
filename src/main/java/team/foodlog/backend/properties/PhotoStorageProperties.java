package team.foodlog.backend.properties;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import team.foodlog.backend.service.photo.PhotoStorageProvider;

@ConfigurationProperties(prefix = "photo-storage")
public record PhotoStorageProperties(

        @NotNull
        PhotoStorageProvider provider

) {}
