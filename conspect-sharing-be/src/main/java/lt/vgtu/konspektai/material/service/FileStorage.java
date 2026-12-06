package lt.vgtu.konspektai.material.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Failų saugykla (D3). Nauji failai pirmiausia patenka į karantiną ir tik po
 * sėkmingos antivirusinės patikros perkeliami į viešai pasiekiamą saugyklą.
 */
@Component
public class FileStorage {

    private final Path quarantine;
    private final Path store;

    public FileStorage(@Value("${app.storage.dir}") String root) {
        Path base = Path.of(root).toAbsolutePath().normalize();
        this.quarantine = base.resolve("quarantine");
        this.store = base.resolve("store");
    }

    @PostConstruct
    void init() throws IOException {
        Files.createDirectories(quarantine);
        Files.createDirectories(store);
    }

    public String saveToQuarantine(InputStream content) {
        String key = UUID.randomUUID().toString();
        try (content) {
            Files.copy(content, quarantine.resolve(key), StandardCopyOption.REPLACE_EXISTING);
            return key;
        } catch (IOException e) {
            throw new UncheckedIOException("Nepavyko išsaugoti failo", e);
        }
    }

    public Path quarantined(String key) {
        return quarantine.resolve(safe(key));
    }

    public void promote(String key) {
        try {
            Files.move(quarantine.resolve(safe(key)), store.resolve(safe(key)), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Nepavyko perkelti failo iš karantino", e);
        }
    }

    public Path stored(String key) {
        return store.resolve(safe(key));
    }

    public void deleteQuietly(String key) {
        try {
            Files.deleteIfExists(quarantine.resolve(safe(key)));
            Files.deleteIfExists(store.resolve(safe(key)));
        } catch (IOException ignored) {
            // failas jau pašalintas arba užrakintas – nekritinė situacija
        }
    }

    private static String safe(String key) {
        return UUID.fromString(key).toString();
    }
}
