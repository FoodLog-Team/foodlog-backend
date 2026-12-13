package team.foodlog.backend.exception.handler;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toList;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import team.foodlog.backend.exception.EmailAlreadyRegisteredException;
import team.foodlog.backend.exception.EntityNotFoundException;
import team.foodlog.backend.exception.InvalidMealItemNameException;
import team.foodlog.backend.exception.InvalidPhotoException;
import team.foodlog.backend.exception.InvalidTimezoneException;
import team.foodlog.backend.exception.MealEntryItemNotReadyException;
import team.foodlog.backend.exception.MealEntryNotReadyException;
import team.foodlog.backend.exception.PhotoNotFoundException;
import team.foodlog.backend.exception.PhotoStorageException;
import team.foodlog.backend.exception.RefreshTokenExpiredException;
import team.foodlog.backend.exception.RefreshTokenNotFoundException;
import team.foodlog.backend.exception.RevokedRefreshTokenUsageException;
import team.foodlog.backend.exception.UserNutritionProfileAlreadyCreatedException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public ResponseEntity<ErrorResponse> handleEmailAlreadyRegistered(
            EmailAlreadyRegisteredException e, HttpServletRequest request
    ) {

        logWarn("Registration failed", request, e);

        return buildResponse(HttpStatus.CONFLICT, "This email is already in use");
    }

    @ExceptionHandler(RefreshTokenNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRefreshTokenNotFound(
            RefreshTokenNotFoundException e, HttpServletRequest request
    ) {
        String message = "Refresh token was not found";

        logWarn(message, request, e);
        return buildResponse(HttpStatus.NOT_FOUND, message);
    }

    @ExceptionHandler(RefreshTokenExpiredException.class)
    public ResponseEntity<ErrorResponse> handleRefreshTokenExpired(
            RefreshTokenExpiredException e, HttpServletRequest request
    ) {
        String message = "Refresh token is expired";

        logWarn(message, request, e);
        return buildResponse(HttpStatus.UNAUTHORIZED, message);
    }

    @ExceptionHandler(RevokedRefreshTokenUsageException.class)
    public ResponseEntity<ErrorResponse> handleRevokedRefreshTokenUsage(
            RevokedRefreshTokenUsageException e, HttpServletRequest request
    ) {
        log.warn(
                """
                SECURITY EVENT: Revoked refresh token reuse.
                User ID: {}
                Refresh Token ID: {}
                Client IP: {}
                User Agent: {}
                Origin: {}
                Request URI: {}
                """,
                e.getUserId(),
                e.getRefreshTokenId(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent"),
                request.getHeader("Origin"),
                request.getRequestURI()
        );

        return buildResponse(HttpStatus.UNAUTHORIZED,
                "Revoked refresh token reuse detected");
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ErrorResponse> handleMultipart(
            MultipartException e, HttpServletRequest request
    ) {
        String message = "Malformed multipart request. "
                + "Check the Content-Type header and boundary parameter.";

        logError(message, request, e);
        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(InvalidPhotoException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPhoto(
            InvalidPhotoException e, HttpServletRequest request
    ) {
        String message = "Invalid photo";

        logWarn(message, request, e);
        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFound(
            EntityNotFoundException e, HttpServletRequest request
    ) {
        String message = "Entity was not found";

        logWarn(message, request, e);
        return buildResponse(HttpStatus.NOT_FOUND, message);
    }

    @ExceptionHandler(PhotoNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePhotoNotFound(
            PhotoNotFoundException e, HttpServletRequest request
    ) {
        String message = "Photo was not found";

        logWarn(message, request, e);
        return buildResponse(HttpStatus.NOT_FOUND, message);
    }

    @ExceptionHandler(PhotoStorageException.class)
    public ResponseEntity<ErrorResponse> handlePhotoStorage(
            PhotoStorageException e, HttpServletRequest request
    ) {
        String message = "Photo operation failed";

        logError(message, request, e);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, message);
    }

    @ExceptionHandler(InvalidMealItemNameException.class)
    public ResponseEntity<ErrorResponse> handleInvalidMealItemName(
            InvalidMealItemNameException e, HttpServletRequest request
    ) {
        String message = "Invalid meal item name";

        logWarn(message, request, e);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, message);
    }

    @ExceptionHandler(UserNutritionProfileAlreadyCreatedException.class)
    public ResponseEntity<ErrorResponse> handleUserNutritionProfileAlreadyCreated(
            UserNutritionProfileAlreadyCreatedException e, HttpServletRequest request
    ) {
        String message = "User nutrition profile is already created";

        logWarn(message, request, e);
        return buildResponse(HttpStatus.CONFLICT, message);
    }

    @ExceptionHandler(MealEntryNotReadyException.class)
    public ResponseEntity<ErrorResponse> handleMealEntryNotReady(
            MealEntryNotReadyException e, HttpServletRequest request
    ) {
        String message = "Meal entry is not completed yet";

        logWarn(message, request, e);
        return buildResponse(HttpStatus.CONFLICT, message);
    }

    @ExceptionHandler(MealEntryItemNotReadyException.class)
    public ResponseEntity<ErrorResponse> handleMealEntryItemNotReady(
            MealEntryItemNotReadyException e, HttpServletRequest request
    ) {
        String message = "Meal entry item is still pending";

        logWarn(message, request, e);
        return buildResponse(HttpStatus.CONFLICT, message);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            BadCredentialsException e, HttpServletRequest request
    ) {
        String message = "Wrong email or password";

        logWarn(message, request, e);
        return buildResponse(HttpStatus.UNAUTHORIZED, message);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUsernameNotFound(
            UsernameNotFoundException e, HttpServletRequest request
    ) {
        String message = "Wrong email or password";

        logWarn(message, request, e);
        return buildResponse(HttpStatus.UNAUTHORIZED, message);
    }

    @ExceptionHandler(InvalidTimezoneException.class)
    public ResponseEntity<ErrorResponse> handleInvalidTimezone(
            InvalidTimezoneException e, HttpServletRequest request
    ) {
        String message = "Invalid timezone";

        logWarn(message, request, e);
        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e,
            @NonNull HttpHeaders httpHeaders,
            @NonNull HttpStatusCode status,
            @NonNull WebRequest request
    ) {
        Map<String, List<String>> errors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(groupingBy(
                    FieldError::getField,
                    mapping(
                        fieldError -> Objects.requireNonNullElse(
                            fieldError.getDefaultMessage(),
                            "Validation failed"
                        ),
                        toList()
                    )
            ));

        log.warn("Request validation failed: errors={}", errors, e);

        ValidationErrorResponse errorResponse = new ValidationErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                errors,
                Instant.now()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAll(
            Exception e, HttpServletRequest request
    ) {

        logError("Unhandled exception", request, e);

        return buildResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Internal server error"
        );
    }

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status, String message) {
        return ResponseEntity
                .status(status)
                .body(new ErrorResponse(
                    status.value(),
                    message,
                    Instant.now()
            ));
    }

    private void logWarn(String message, HttpServletRequest request, Exception e) {
        log.warn("{}: method={}, uri={}, exception={}",
                message,
                request.getMethod(),
                request.getRequestURI(),
                e.getClass().getSimpleName()
        );
    }

    private void logError(String message, HttpServletRequest request, Exception e) {
        log.error("{}: type={}, method={}, uri={}",
                message,
                e.getClass().getSimpleName(),
                request.getMethod(),
                request.getRequestURI(),
                e
        );
    }

}
