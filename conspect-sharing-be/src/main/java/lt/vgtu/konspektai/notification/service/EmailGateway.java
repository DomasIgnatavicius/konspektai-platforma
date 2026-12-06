package lt.vgtu.konspektai.notification.service;

/**
 * Išorinės el. pašto paslaugos adapteris. Turi būti idempotentiškas pagal raktą (7NFR).
 */
public interface EmailGateway {

    /** @return paslaugos suteiktas laiško identifikatorius */
    String send(String to, String subject, String body, String link, String idempotencyKey);
}
