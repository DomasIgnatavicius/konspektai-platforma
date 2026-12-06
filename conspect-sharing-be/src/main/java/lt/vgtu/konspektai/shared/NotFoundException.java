package lt.vgtu.konspektai.shared;

/** Objektas nerastas arba vartotojui nepasiekiamas (HTTP 404). */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
