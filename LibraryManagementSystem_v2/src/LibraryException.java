/** Parent of every library error, so Main can catch them all in one place. */
public class LibraryException extends Exception {
    public LibraryException(String message) { super(message); }
}
