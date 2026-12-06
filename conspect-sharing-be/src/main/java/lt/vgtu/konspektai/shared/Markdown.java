package lt.vgtu.konspektai.shared;

import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.stereotype.Component;

/**
 * Konspektų turinio (Markdown: antraštės, sąrašai, paveikslėliai) atvaizdavimas.
 * Neapdorotas HTML išvalomas, kad vartotojo turinys negalėtų įterpti scenarijų.
 */
@Component("markdown")
public class Markdown {

    private final Parser parser = Parser.builder().build();
    private final HtmlRenderer renderer = HtmlRenderer.builder()
            .escapeHtml(true)
            .sanitizeUrls(true)
            .build();

    public String toHtml(String source) {
        if (source == null || source.isBlank()) {
            return "";
        }
        return renderer.render(parser.parse(source));
    }
}
