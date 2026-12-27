package impact.parser;

/** Raised when a folder cannot be analysed at all, with a message meant for the user. */
public class ProjectParseException extends Exception {

    private static final long serialVersionUID = 1L;

    public ProjectParseException(String message) {
        super(message);
    }

    public ProjectParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
