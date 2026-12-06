package lt.vgtu.konspektai.notes.service;

import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.material.domain.ContentView;
import lt.vgtu.konspektai.material.domain.MaterialForm;
import lt.vgtu.konspektai.material.service.MaterialContentProvider;
import lt.vgtu.konspektai.notes.repository.NoteRepository;
import lt.vgtu.konspektai.shared.Markdown;

import org.springframework.stereotype.Component;

/** Paskelbtas konspektas medžiagos puslapyje rodomas kaip tekstas. */
@Component
@RequiredArgsConstructor
public class NoteContentProvider implements MaterialContentProvider {

    private final NoteRepository notes;
    private final Markdown markdown;

    @Override
    public boolean supports(MaterialForm form) {
        return form == MaterialForm.NOTE;
    }

    @Override
    public ContentView render(UUID materialId) {
        String html = notes.findById(materialId).map(n -> markdown.toHtml(n.getContent())).orElse("");
        return new ContentView(html, null, null);
    }
}
