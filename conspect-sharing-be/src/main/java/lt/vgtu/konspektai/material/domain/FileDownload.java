package lt.vgtu.konspektai.material.domain;

import java.nio.file.Path;

/** Atsisiunčiamas (arba peržiūrimas) medžiagos failas. */
public record FileDownload(Path path, String fileName, String mimeType, long size) {
}
