package team.foodlog.backend.exception;

public class MealEntryNotReadyException extends RuntimeException {
    public MealEntryNotReadyException(String message) {
        super(message);
    }
}
