package lt.vgtu.konspektai.notes.controller;

import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.notes.dto.EditorResponse;
import lt.vgtu.konspektai.notes.dto.EmailRequest;
import lt.vgtu.konspektai.notes.dto.HtmlResponse;
import lt.vgtu.konspektai.notes.dto.IdResponse;
import lt.vgtu.konspektai.notes.dto.NoteDtoMapper;
import lt.vgtu.konspektai.notes.dto.NoteRowResponse;
import lt.vgtu.konspektai.notes.dto.PublishRequest;
import lt.vgtu.konspektai.notes.dto.TitleRequest;
import lt.vgtu.konspektai.notes.service.NoteService;
import lt.vgtu.konspektai.shared.UserPrincipal;
import lt.vgtu.konspektai.shared.dto.MessageResponse;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Konspekto rengimas, bendraautorių kvietimas ir paskelbimas (PA8–PA10). Turinio keitimai – per WebSocket. */
@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteApiController {

    private final NoteService noteService;
    private final NoteDtoMapper mapper;

    @GetMapping
    public List<NoteRowResponse> list(@AuthenticationPrincipal UserPrincipal me) {
        return mapper.toResponses(noteService.myNotes(me.id()));
    }

    @PostMapping
    public IdResponse create(@AuthenticationPrincipal UserPrincipal me, @RequestBody TitleRequest body) {
        return new IdResponse(noteService.create(me.id(), body.title() == null ? "" : body.title()));
    }

    @GetMapping("/{id}")
    public EditorResponse editor(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id) {
        return mapper.toResponse(noteService.editor(id, me));
    }

    @GetMapping("/{id}/preview")
    public HtmlResponse preview(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id) {
        return new HtmlResponse(noteService.previewHtml(id, me));
    }

    @PostMapping("/{id}/invite")
    public MessageResponse invite(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id,
                                  @RequestBody EmailRequest body) {
        noteService.invite(id, me, body.email() == null ? "" : body.email());
        return new MessageResponse("Bendraautoris pakviestas.");
    }

    @DeleteMapping("/{id}/coauthors/{userId}")
    public MessageResponse revoke(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id,
                                  @PathVariable UUID userId) {
        noteService.revoke(id, me, userId);
        return new MessageResponse("Redagavimo teisė atšaukta.");
    }

    @PostMapping("/{id}/publish")
    public MessageResponse publish(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id,
                                   @RequestBody PublishRequest body) {
        noteService.publish(id, me.id(), mapper.toMetadata(body));
        return new MessageResponse("Konspektas paskelbtas.");
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id) {
        noteService.delete(id, me.id());
        return new MessageResponse("Konspektas ištrintas.");
    }
}
