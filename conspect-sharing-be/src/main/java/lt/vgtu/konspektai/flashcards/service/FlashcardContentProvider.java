package lt.vgtu.konspektai.flashcards.service;

import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.flashcards.repository.FlashcardRepository;
import lt.vgtu.konspektai.material.domain.ContentView;
import lt.vgtu.konspektai.material.domain.MaterialForm;
import lt.vgtu.konspektai.material.service.MaterialContentProvider;

import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

/** Paskelbtam rinkiniui vietoje atsisiuntimo rodomas kartojimo veiksmas. */
@Component
@RequiredArgsConstructor
public class FlashcardContentProvider implements MaterialContentProvider {

    private final FlashcardRepository cards;

    @Override
    public boolean supports(MaterialForm form) {
        return form == MaterialForm.FLASHCARDS;
    }

    @Override
    public ContentView render(UUID materialId) {
        long count = cards.countBySetId(materialId);
        StringBuilder html = new StringBuilder("<p>Rinkinyje yra <strong>").append(count).append("</strong> kortelių.</p><ul>");
        cards.findBySetIdOrderBySortOrderAsc(materialId).stream().limit(5)
                .forEach(c -> html.append("<li>").append(HtmlUtils.htmlEscape(c.getQuestion())).append("</li>"));
        html.append("</ul>");
        return new ContentView(html.toString(), "Kartoti korteles", "/flashcards/" + materialId + "/study");
    }
}
