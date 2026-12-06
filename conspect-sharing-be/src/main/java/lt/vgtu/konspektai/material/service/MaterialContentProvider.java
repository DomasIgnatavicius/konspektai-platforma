package lt.vgtu.konspektai.material.service;

import java.util.UUID;

import lt.vgtu.konspektai.material.domain.ContentView;
import lt.vgtu.konspektai.material.domain.MaterialForm;

/**
 * SPI: kiti moduliai (konspektai, kortelės) pateikia savo turinio formos atvaizdavimą
 * medžiagos peržiūros puslapiui. Taip medžiagos modulis nepriklauso nuo jų.
 */
public interface MaterialContentProvider {

    boolean supports(MaterialForm form);

    ContentView render(UUID materialId);

    /**
     * @param html        saugus (išvalytas) HTML turinys
     * @param actionLabel papildomo veiksmo pavadinimas (pvz., „Kartoti korteles“) arba {@code null}
     * @param actionUrl   papildomo veiksmo nuoroda arba {@code null}
     */}
