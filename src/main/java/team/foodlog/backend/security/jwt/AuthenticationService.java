package team.foodlog.backend.security.jwt;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.foodlog.backend.dto.auth.ChangeUserTimezoneRequestDto;
import team.foodlog.backend.dto.auth.EmailAvailabilityRequestDto;
import team.foodlog.backend.dto.auth.EmailAvailabilityResponseDto;
import team.foodlog.backend.dto.auth.login.UserLoginRequestDto;
import team.foodlog.backend.dto.auth.register.UserRegistrationRequestDto;
import team.foodlog.backend.dto.auth.token.RefreshTokenDto;
import team.foodlog.backend.dto.auth.token.TokenPairDto;
import team.foodlog.backend.exception.EmailAlreadyRegisteredException;
import team.foodlog.backend.exception.EntityNotFoundException;
import team.foodlog.backend.exception.InvalidTimezoneException;
import team.foodlog.backend.exception.RevokedRefreshTokenUsageException;
import team.foodlog.backend.model.User;
import team.foodlog.backend.repository.UserRepository;
import team.foodlog.backend.security.refresh.RefreshTokenService;
import team.foodlog.backend.service.nutrition.profile.UserNutritionProfileService;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticatedUserIdSupplier userIdSupplier;

    private final JwtService jwtService;

    private final RefreshTokenService refreshTokenService;

    private final UserRepository userRepository;

    private final UserNutritionProfileService userNutritionProfileService;

    @Transactional
    public TokenPairDto register(UserRegistrationRequestDto requestDto) {
        String email = normalizeEmail(requestDto.email());
        ZoneId zone = parseTimezone(requestDto.timezone());

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException(
                    "Account with this email is already registered");
        }

        User user = new User(
                email,
                passwordEncoder.encode(requestDto.password()),
                zone.getId()
        );

        userRepository.saveAndFlush(user);

        Long userId = user.getId();

        userNutritionProfileService.createDefault(userId);

        return new TokenPairDto(
                jwtService.generateAccessToken(userId),
                refreshTokenService.create(userId).refreshToken()
        );
    }

    @Transactional
    public TokenPairDto login(UserLoginRequestDto requestDto) {
        String email = normalizeEmail(requestDto.email());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email, requestDto.password()
                )
        );

        if (!(authentication.getPrincipal() instanceof UserDetails user)) {
            throw new IllegalStateException("Invalid authentication principal");
        }

        Long userId = userRepository.findByEmail(user.getUsername())
                .orElseThrow(
                        () -> new IllegalStateException(
                                "Authentication was not synced properly with database")
                ).getId();

        return new TokenPairDto(
                jwtService.generateAccessToken(userId),
                refreshTokenService.create(userId).refreshToken()
        );
    }

    @Transactional(noRollbackFor = RevokedRefreshTokenUsageException.class)
    public TokenPairDto refresh(String token) {
        RefreshTokenDto refreshTokenDto = refreshTokenService.rotate(token);

        return new TokenPairDto(
                jwtService.generateAccessToken(refreshTokenDto.userId()),
                refreshTokenDto.refreshToken()
        );
    }

    public void logout(String token) {
        refreshTokenService.revoke(token);
    }

    public void logoutAll() {
        refreshTokenService.revokeAll(userIdSupplier.get());
    }

    @Transactional(readOnly = true)
    public EmailAvailabilityResponseDto checkEmailAvailability(
                EmailAvailabilityRequestDto requestDto
    ) {

        return new EmailAvailabilityResponseDto(
                !userRepository.existsByEmail(requestDto.email())
        );
    }

    @Transactional
    public void changeTimezone(ChangeUserTimezoneRequestDto requestDto) {
        userRepository.findById(userIdSupplier.get())
                .orElseThrow(
                        () -> new EntityNotFoundException("User was not found")
                )
                .setTimezone(parseTimezone(requestDto.timezone()).getId());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private ZoneId parseTimezone(String timezone) {
        try {
            return ZoneId.of(timezone);
        } catch (DateTimeException e) {
            throw new InvalidTimezoneException("Invalid timezone: " + timezone);
        }
    }

}
