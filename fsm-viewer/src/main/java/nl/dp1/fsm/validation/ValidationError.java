package nl.dp1.fsm.validation;

public class ValidationError {
    private final String message;
    private final String elementId;

    public ValidationError(String message, String elementId) {
        this.message = message;
        this.elementId = elementId;
    }

    public ValidationError(String message) {
        this(message, null);
    }

    public String getMessage()   { return message; }
    public String getElementId() { return elementId; }

    @Override
    public String toString() {
        return elementId != null ? "[" + elementId + "] " + message : message;
    }
}
