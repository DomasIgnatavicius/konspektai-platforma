package lt.vgtu.konspektai.shared;

import lombok.Getter;

/**
 * Verslo taisyklės pažeidimas, kurio priežastis rodoma vartotojui. Pasirenkamas {@code code} perduodamas
 * API atsakyme, kad sąsaja galėtų pasiūlyti tolesnį veiksmą (pvz., {@code EMAIL_NOT_VERIFIED}).
 */
@Getter
public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String message) {
        this(message, null);
    }

    public BusinessException(String message, String code) {
        super(message);
        this.code = code;
    }
}
