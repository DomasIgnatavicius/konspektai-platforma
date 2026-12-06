package lt.vgtu.konspektai.account.dto;

/** El. pašto patvirtinimas, slaptažodžio atkūrimo užklausa ir naujo slaptažodžio nustatymas. */
public record TokenRequest(String token, String email, String password) {
}
