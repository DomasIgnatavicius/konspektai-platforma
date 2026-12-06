package lt.vgtu.konspektai.material.service;

import java.nio.file.Path;

import lt.vgtu.konspektai.material.domain.ScanStatus;

/** Antivirusinio tikrintuvo prievadas (4NFR). Gamyboje jungiamas, pvz., ClamAV adapteris. */
public interface VirusScanner {

    ScanStatus scan(Path file);
}
