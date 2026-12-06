package lt.vgtu.konspektai.shared;

/** Vartotojas neturi teisės atlikti veiksmo (HTTP 403, 3NFR). */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
