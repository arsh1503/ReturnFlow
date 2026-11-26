package member3;

/**
 * Custom checked exception (Syllabus: Exception Handling - custom exceptions).
 * Thrown when a Return ID or Customer ID searched by the user does not exist.
 */
public class RecordNotFoundException extends Exception {

    private static final long serialVersionUID = 1L;

    public RecordNotFoundException(String message) {
        super(message);
    }
}
