package team.foodlog.backend.exception;

public class MealEntryItemNotReadyException extends RuntimeException {
    public MealEntryItemNotReadyException(String message) {
        super(message);
    }
}
