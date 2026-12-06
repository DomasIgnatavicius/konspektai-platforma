package lt.vgtu.konspektai.material.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import lt.vgtu.konspektai.material.domain.ScanStatus;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Paprastas parašais pagrįstas tikrintuvas: atpažįsta EICAR testinį virusą ir vykdomųjų
 * failų (PE/ELF) antraštes. Režimas {@code unavailable} imituoja nepasiekiamą tikrintuvą.
 */
@Component
public class SignatureVirusScanner implements VirusScanner {

    private static final String EICAR = "X5O!P%@AP[4\\PZX54(P^)7CC)7}$EICAR-STANDARD-ANTIVIRUS-TEST-FILE!$H+H*";

    private final String mode;

    SignatureVirusScanner(@Value("${app.scanner.mode:signature}") String mode) {
        this.mode = mode;
    }

    @Override
    public ScanStatus scan(Path file) {
        if ("unavailable".equalsIgnoreCase(mode)) {
            return ScanStatus.UNAVAILABLE;
        }
        try {
            byte[] bytes = Files.readAllBytes(file);
            if (bytes.length >= 2 && bytes[0] == 'M' && bytes[1] == 'Z') {
                return ScanStatus.INFECTED;
            }
            if (bytes.length >= 4 && bytes[0] == 0x7F && bytes[1] == 'E' && bytes[2] == 'L' && bytes[3] == 'F') {
                return ScanStatus.INFECTED;
            }
            String text = new String(bytes, StandardCharsets.ISO_8859_1);
            return text.contains(EICAR) ? ScanStatus.INFECTED : ScanStatus.CLEAN;
        } catch (IOException e) {
            return ScanStatus.UNAVAILABLE;
        }
    }
}
