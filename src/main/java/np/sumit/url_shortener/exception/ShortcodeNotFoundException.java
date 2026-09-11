package np.sumit.url_shortener.exception;

public class ShortcodeNotFoundException extends RuntimeException {
    public ShortcodeNotFoundException(String message) {
        super(message);
    }
}
