package team.foodlog.backend.security.jwt;

import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import team.foodlog.backend.exception.EntityNotFoundException;
import team.foodlog.backend.repository.UserRepository;

@Component
@RequiredArgsConstructor
public class AuthenticatedUserTimezoneProvider {

    private final UserRepository userRepository;

    private final AuthenticatedUserIdSupplier userIdSupplier;

    @Transactional(readOnly = true)
    public ZoneId get() {
        return ZoneId.of(userRepository.findTimezoneById(userIdSupplier.get())
                .orElseThrow(
                        () -> new EntityNotFoundException("User was not found")
                )
        );
    }
}
