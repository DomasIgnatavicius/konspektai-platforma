package lt.vgtu.konspektai.shared;

import lombok.RequiredArgsConstructor;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Absoliučios nuorodos į naudotojo sąsają (el. laiškams). Sąsaja veikia atskirai nuo API, todėl jos adresas
 * nustatomas {@code app.ui-url}, o ne išvedamas iš API užklausos. Reikšmė skaitoma kiekvieną kartą, kad testuose
 * galėtų rodyti į atsitiktinį prievadą ({@code ${local.server.port}}).
 */
@Component
@RequiredArgsConstructor
public class UiLinks {

    private final Environment environment;

    /** @param path kelias sąsajoje, pvz. {@code /verify?token=...} */
    public String to(String path) {
        String base = environment.getRequiredProperty("app.ui-url");
        return (base.endsWith("/") ? base.substring(0, base.length() - 1) : base) + path;
    }
}
