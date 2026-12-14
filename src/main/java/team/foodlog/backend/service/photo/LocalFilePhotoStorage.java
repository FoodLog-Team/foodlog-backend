package team.foodlog.backend.service.photo;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import team.foodlog.backend.exception.InvalidPhotoException;
import team.foodlog.backend.exception.PhotoStorageException;
import team.foodlog.backend.model.enums.PhotoFormat;
import team.foodlog.backend.properties.PhotoStorageProperties;

@Component
@ConditionalOnProperty(
        name = "photo-storage.provider",
        havingValue = "LOCAL_FILES",
        matchIfMissing = true
)
public class LocalFilePhotoStorage implements PhotoStorage {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private final Path rootDirectory;

    public LocalFilePhotoStorage(PhotoStorageProperties properties) {
        this.rootDirectory = Path.of(properties.local().directory())
                .toAbsolutePath()
                .normalize();
    }

    @Override
    public StoredPhoto store(MultipartFile file, Long mealEntryId, PhotoFormat format) {
        if (file.isEmpty() || file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidPhotoException("Invalid photo size");
        }

        Path mealEntryDirectory = rootDirectory
                .resolve("meal-entries")
                .resolve(mealEntryId.toString())
                .normalize();

        if (!mealEntryDirectory.startsWith(rootDirectory)) {
            throw new IllegalArgumentException("Invalid storage path");
        }

        String filename = UUID.randomUUID() + "." + format.getExtension();

        String storageKey = "meal-entries/" + mealEntryId + "/" + filename;

        Path temp = null;

        try {
            Files.createDirectories(mealEntryDirectory);
            temp = Files.createTempFile(mealEntryDirectory, filename, ".part");

            try (
                    InputStream inputStream = file.getInputStream();
                    OutputStream outputStream = Files.newOutputStream(
                            temp,
                            StandardOpenOption.WRITE,
                            StandardOpenOption.TRUNCATE_EXISTING
                    )
            ) {
                inputStream.transferTo(outputStream);
            }

            Path target = mealEntryDirectory.resolve(filename).normalize();

            if (!target.startsWith(mealEntryDirectory)) {
                throw new IllegalArgumentException("Invalid target path");
            }

            try {
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target);
            }

            return new StoredPhoto(
                    storageKey, this.getUrl(storageKey)
            );

        } catch (IOException e) {
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException cleanupException) {
                    e.addSuppressed(cleanupException);
                }
            }

            throw new PhotoStorageException("Failed to store meal photo", e);
        }
    }

    @Override
    public String getUrl(String storageKey) {
        return null;
    }

    @Override
    public PhotoContent getContent(String storageKey) {
        Path path = resolve(storageKey);

        try {
            return new PhotoContent.Binary(
                    Files.readAllBytes(path),
                    Files.probeContentType(path)
            );
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void delete(String storageKey) {
        try {
            Files.deleteIfExists(resolve(storageKey));
        } catch (IOException e) {
            throw new PhotoStorageException("Failed to delete meal photo", e);
        }
    }

    private Path resolve(String storageKey) {
        Path path = rootDirectory.resolve(storageKey).normalize();

        if (!path.startsWith(rootDirectory)) {
            throw new IllegalArgumentException("Invalid storage key");
        }

        return path;
    }
}
