package lt.vgtu.konspektai.notes.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import lombok.extern.slf4j.Slf4j;
import lt.vgtu.konspektai.notes.domain.NoteAccessRevoked;
import lt.vgtu.konspektai.notes.domain.TextOp;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

/**
 * Bendro redagavimo kanalų registras: prisijungę redaguotojai, kiekvieno konspekto užraktas
 * ir pastarųjų pakeitimų žurnalas, pagal kurį transformuojami lygiagretūs pakeitimai.
 */
@Slf4j
@Component
public class CollabHub {

    private static final int MAX_LOG = 1000;

    private final Map<UUID, Object> locks = new ConcurrentHashMap<>();
    private final Map<UUID, OpLog> logs = new ConcurrentHashMap<>();
    private final Map<UUID, Map<String, Participant>> channels = new ConcurrentHashMap<>();

    public Object lock(UUID noteId) {
        return locks.computeIfAbsent(noteId, id -> new Object());
    }

    /** Pakeitimai, pritaikyti po {@code base} redakcijos, arba tuščia – jei žurnale jų nebėra. */
    Optional<List<TextOp>> opsSince(UUID noteId, long base, long current) {
        OpLog log = logs.get(noteId);
        if (log == null || base < log.startRevision || current != log.startRevision + log.ops.size()) {
            return Optional.empty();
        }
        return Optional.of(List.copyOf(log.ops.subList((int) (base - log.startRevision), log.ops.size())));
    }

    /** Užregistruoja pakeitimą, kuris redakciją {@code newRevision - 1} pavertė {@code newRevision}. */
    void record(UUID noteId, long newRevision, TextOp op) {
        OpLog log = logs.computeIfAbsent(noteId, id -> new OpLog(newRevision - 1));
        if (log.startRevision + log.ops.size() != newRevision - 1) {
            log.startRevision = newRevision - 1;
            log.ops.clear();
        }
        log.ops.add(op);
        if (log.ops.size() > MAX_LOG) {
            log.ops.removeFirst();
            log.startRevision++;
        }
    }

    public void join(UUID noteId, WebSocketSession session, UUID userId, String displayName) {
        channels.computeIfAbsent(noteId, id -> new ConcurrentHashMap<>())
                .put(session.getId(), new Participant(session, userId, displayName));
    }

    public void leave(UUID noteId, WebSocketSession session) {
        Map<String, Participant> channel = channels.get(noteId);
        if (channel != null) {
            channel.remove(session.getId());
        }
    }

    public List<String> presence(UUID noteId) {
        return channels.getOrDefault(noteId, Map.of()).values().stream()
                .map(Participant::displayName)
                .distinct()
                .sorted()
                .toList();
    }

    public void send(WebSocketSession session, String payload) {
        try {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(payload));
            }
        } catch (IOException | IllegalStateException e) {
            log.debug("Nepavyko išsiųsti pranešimo sesijai {}", session.getId(), e);
        }
    }

    public void broadcast(UUID noteId, String payload, String exceptSessionId) {
        channels.getOrDefault(noteId, Map.of()).values().stream()
                .filter(p -> !p.session().getId().equals(exceptSessionId))
                .forEach(p -> send(p.session(), payload));
    }

    /** Atšaukus bendraautorystę uždaromas vartotojo redagavimo kanalas. */
    @EventListener
    public void onRevoked(NoteAccessRevoked event) {
        new ArrayList<>(channels.getOrDefault(event.noteId(), Map.of()).values()).stream()
                .filter(p -> p.userId().equals(event.userId()))
                .forEach(p -> {
                    send(p.session(), "{\"type\":\"revoked\"}");
                    try {
                        p.session().close(new CloseStatus(4003, "revoked"));
                    } catch (IOException e) {
                        log.debug("Nepavyko uždaryti sesijos", e);
                    }
                    leave(event.noteId(), p.session());
                });
    }

    private record Participant(WebSocketSession session, UUID userId, String displayName) {
    }

    private static final class OpLog {
        private long startRevision;
        private final List<TextOp> ops = new ArrayList<>();

        private OpLog(long startRevision) {
            this.startRevision = startRevision;
        }
    }
}
