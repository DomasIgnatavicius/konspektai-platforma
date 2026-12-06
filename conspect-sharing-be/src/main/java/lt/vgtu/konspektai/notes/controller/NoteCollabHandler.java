package lt.vgtu.konspektai.notes.controller;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lt.vgtu.konspektai.notes.domain.NoteAccess;
import lt.vgtu.konspektai.notes.domain.NoteSnapshot;
import lt.vgtu.konspektai.notes.domain.TextOp;
import lt.vgtu.konspektai.notes.dto.CollabMessage;
import lt.vgtu.konspektai.notes.dto.NoteDtoMapper;
import lt.vgtu.konspektai.notes.service.CollabHub;
import lt.vgtu.konspektai.notes.service.NoteService;
import lt.vgtu.konspektai.shared.BusinessException;
import lt.vgtu.konspektai.shared.ForbiddenException;
import lt.vgtu.konspektai.shared.UserPrincipal;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * Bendro konspekto redagavimo kanalas (WSS, 8FR, 6NFR). Klientas siunčia pakeitimus kaip
 * {@code {type:"op", base, start, del, ins}}; serveris patikrina teises, suderina pakeitimą ir
 * išsiunčia naują būseną visiems dalyviams.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NoteCollabHandler extends TextWebSocketHandler {

    private static final String NOTE_ID = "noteId";
    private static final String USER = "user";
    private static final String SAFE_SESSION = "safeSession";

    private final NoteService noteService;
    private final NoteDtoMapper mapper;
    private final CollabHub hub;
    private final JsonMapper json;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        UUID noteId = noteId(session.getUri());
        UserPrincipal user = principal(session);
        if (noteId == null || user == null || noteService.access(noteId, user.id()) == NoteAccess.NONE) {
            session.close(CloseStatus.POLICY_VIOLATION.withReason("forbidden"));
            return;
        }
        WebSocketSession safe = new ConcurrentWebSocketSessionDecorator(session, 5_000, 4 * 1024 * 1024);
        session.getAttributes().put(NOTE_ID, noteId);
        session.getAttributes().put(USER, user);
        session.getAttributes().put(SAFE_SESSION, safe);
        synchronized (hub.lock(noteId)) {
            NoteSnapshot snapshot = noteService.snapshot(noteId);
            hub.join(noteId, safe, user.id(), user.displayName());
            hub.send(safe, json.writeValueAsString(message("init", snapshot.revision(), snapshot.content())));
        }
        broadcastPresence(noteId);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        UUID noteId = (UUID) session.getAttributes().get(NOTE_ID);
        UserPrincipal user = (UserPrincipal) session.getAttributes().get(USER);
        WebSocketSession safe = (WebSocketSession) session.getAttributes().get(SAFE_SESSION);
        if (noteId == null || user == null || safe == null) {
            return;
        }
        CollabMessage in = json.readValue(message.getPayload(), CollabMessage.class);
        if (!"op".equals(in.type())) {
            return;
        }
        try {
            TextOp op = mapper.toOp(in);
            noteService.apply(noteId, user.id(), in.base(), op, result -> {
                if (result.resync()) {
                    hub.send(safe, json.writeValueAsString(message("resync", result.revision(), result.content())));
                    return;
                }
                Map<String, Object> ack = message("ack", result.revision(), result.content());
                ack.put("seq", in.seq());
                hub.send(safe, json.writeValueAsString(ack));
                Map<String, Object> remote = message("remote", result.revision(), result.content());
                remote.put("by", user.displayName());
                hub.broadcast(noteId, json.writeValueAsString(remote), safe.getId());
            });
        } catch (ForbiddenException e) {
            hub.send(safe, json.writeValueAsString(Map.of("type", "error", "message", e.getMessage())));
            session.close(new CloseStatus(4003, "forbidden"));
        } catch (BusinessException | IllegalArgumentException e) {
            hub.send(safe, json.writeValueAsString(Map.of("type", "error", "message", e.getMessage())));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        UUID noteId = (UUID) session.getAttributes().get(NOTE_ID);
        WebSocketSession safe = (WebSocketSession) session.getAttributes().get(SAFE_SESSION);
        if (noteId != null && safe != null) {
            hub.leave(noteId, safe);
            broadcastPresence(noteId);
        }
    }

    private void broadcastPresence(UUID noteId) {
        List<String> users = hub.presence(noteId);
        hub.broadcast(noteId, json.writeValueAsString(Map.of("type", "presence", "users", users)), "");
    }

    private static Map<String, Object> message(String type, long revision, String content) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("type", type);
        map.put("revision", revision);
        map.put("content", content);
        return map;
    }

    private static UUID noteId(URI uri) {
        if (uri == null) {
            return null;
        }
        String path = uri.getPath();
        try {
            return UUID.fromString(path.substring(path.lastIndexOf('/') + 1));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static UserPrincipal principal(WebSocketSession session) {
        if (session.getPrincipal() instanceof Authentication auth && auth.getPrincipal() instanceof UserPrincipal user) {
            return user;
        }
        return null;
    }

}
