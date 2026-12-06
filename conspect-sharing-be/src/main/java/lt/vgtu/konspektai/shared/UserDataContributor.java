package lt.vgtu.konspektai.shared;

import java.util.UUID;

/**
 * BDAR (12NFR) SPI: kiekvienas modulis, saugantis vartotojo duomenis, juos eksportuoja
 * ir ištrina. Paskyros modulis kviečia visas realizacijas nepriklausydamas nuo jų.
 */
public interface UserDataContributor {

    /** Sekcijos pavadinimas eksporto faile. */
    String section();

    /** Eksportuojami vartotojo duomenys (serializuojami į JSON). */
    Object export(UUID userId);

    /** Ištrina arba anonimizuoja vartotojo duomenis. */
    void erase(UUID userId);
}
