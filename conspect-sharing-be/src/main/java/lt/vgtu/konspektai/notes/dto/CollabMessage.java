package lt.vgtu.konspektai.notes.dto;

/**
 * Kliento WebSocket pranešimas: {@code op} – pakeitimas ({@code start}, ištrinamų simbolių skaičius {@code del},
 * įterpiamas tekstas {@code ins}) bazinei revizijai {@code base}; {@code seq} – kliento eilės numeris.
 */
public record CollabMessage(String type, long base, int start, int del, String ins, long seq) {
}
