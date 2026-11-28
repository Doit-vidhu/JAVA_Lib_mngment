/** Bad input line: unknown command, missing fields or a non-number where a number is needed. */
public class InvalidCommandException extends LibraryException {
    public InvalidCommandException(String message) { super(message); }
}
