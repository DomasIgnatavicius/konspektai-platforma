package lt.vgtu.konspektai.catalog.controller;

import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.catalog.domain.CatalogKind;
import lt.vgtu.konspektai.catalog.dto.CatalogDtoMapper;
import lt.vgtu.konspektai.catalog.dto.CatalogTreeResponse;
import lt.vgtu.konspektai.catalog.dto.GroupResponse;
import lt.vgtu.konspektai.catalog.dto.NameRequest;
import lt.vgtu.konspektai.catalog.service.CatalogAdminService;
import lt.vgtu.konspektai.catalog.service.CatalogService;
import lt.vgtu.konspektai.shared.UserPrincipal;
import lt.vgtu.konspektai.shared.dto.MessageResponse;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Studijų klasifikacija, grupės (U29) ir klasifikatorių administravimas (13FR). */
@RestController
@RequiredArgsConstructor
public class CatalogApiController {

    private final CatalogService catalogService;
    private final CatalogAdminService adminService;
    private final CatalogDtoMapper mapper;

    @GetMapping("/api/catalog/tree")
    public CatalogTreeResponse tree() {
        return mapper.toResponse(catalogService.tree());
    }

    @GetMapping("/api/groups")
    public List<GroupResponse> groups(@AuthenticationPrincipal UserPrincipal me) {
        return mapper.toGroupResponses(adminService.groupsFor(me.id()));
    }

    @PostMapping("/api/groups/{id}/join")
    public MessageResponse join(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id) {
        adminService.join(me.id(), id);
        return new MessageResponse("Prisijungėte prie grupės.");
    }

    @PostMapping("/api/groups/{id}/leave")
    public MessageResponse leave(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id) {
        adminService.leave(me.id(), id);
        return new MessageResponse("Išėjote iš grupės.");
    }

    @PostMapping("/api/admin/catalog/{kind}")
    public MessageResponse create(@PathVariable CatalogKind kind, @RequestBody NameRequest body) {
        adminService.create(kind, body.name(), body.parentId());
        return new MessageResponse("Įrašas „" + body.name().trim() + "“ sukurtas.");
    }

    @PutMapping("/api/admin/catalog/{kind}/{id}")
    public MessageResponse rename(@PathVariable CatalogKind kind, @PathVariable UUID id, @RequestBody NameRequest body) {
        adminService.rename(kind, id, body.name());
        return new MessageResponse("Pavadinimas pakeistas.");
    }

    @DeleteMapping("/api/admin/catalog/{kind}/{id}")
    public MessageResponse delete(@PathVariable CatalogKind kind, @PathVariable UUID id) {
        adminService.delete(kind, id);
        return new MessageResponse("Įrašas pašalintas.");
    }
}
