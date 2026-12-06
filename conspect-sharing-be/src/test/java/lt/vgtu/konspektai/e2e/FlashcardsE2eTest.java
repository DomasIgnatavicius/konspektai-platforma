package lt.vgtu.konspektai.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;

import org.junit.jupiter.api.Test;

/** PA11: kortelės kūrimas iš konspekto fragmento, rinkinio pildymas, paskelbimas ir kartojimas. */
class FlashcardsE2eTest extends E2eSupport {

    @Test
    void cardCreatedFromNoteSelectionAndSetPublished() {
        Page page = newPage();
        registerAndLogin(page, "cards", "Kortelininkas");

        page.navigate("/notes");
        page.getByTestId("note-title").fill("Išvestinės");
        page.getByTestId("note-create").click();
        waitSaved(page);
        page.getByTestId("note-content").click();
        page.keyboard().type("Išvestinė – funkcijos kitimo greitis.");
        waitSaved(page);

        // Pažymimas fragmentas ir iš jo sukuriama kortelė
        page.getByTestId("note-content").evaluate("el => el.setSelectionRange(12, 36)");
        page.getByTestId("card-from-selection").click();
        assertThat(page.getByTestId("card-answer")).hasValue("funkcijos kitimo greitis");
        page.getByTestId("card-question").fill("Kas yra išvestinė?");
        page.getByTestId("card-new-set").fill("Išvestinių kortelės");
        page.getByTestId("card-save").click();
        assertThat(page.getByTestId("card-result")).hasText("Kortelė sukurta.");

        page.navigate("/flashcards");
        assertThat(page.getByTestId("set-row")).hasCount(1);
        assertThat(page.getByTestId("set-card-count")).hasText("1");
        page.getByTestId("set-row").locator("a").first().click();
        assertThat(page.getByTestId("set-heading")).hasText("Išvestinių kortelės");
        assertThat(page.locator("text=Sukurta iš konspekto")).containsText("Išvestinės");

        page.getByTestId("new-question").fill("Kaip žymima išvestinė?");
        page.getByTestId("new-answer").fill("f'(x)");
        page.getByTestId("add-card").click();
        assertThat(page.getByTestId("card")).hasCount(2);

        page.getByTestId("publish-rights").check();
        selectCatalog(page, "Matematinė analizė", "Išvestinės", "Mokymosi kortelės");
        page.getByTestId("publish-submit").click();
        assertThat(page.getByTestId("flash-success")).hasText("Kortelių rinkinys paskelbtas.");

        page.getByTestId("content-action").click();
        assertThat(page.getByTestId("study-pos")).hasText("1");
        assertThat(page.getByTestId("study-question").first()).hasText("Kas yra išvestinė?");
        page.getByTestId("study-flip").click();
        assertThat(page.getByTestId("study-card").first()).hasClass(java.util.regex.Pattern.compile(".*flipped.*"));
        page.getByTestId("study-next").click();
        assertThat(page.getByTestId("study-pos")).hasText("2");
    }

    @Test
    void emptySetCannotBePublished() {
        Page page = newPage();
        registerAndLogin(page, "emptyset", "Tuščias");
        page.navigate("/flashcards");
        page.getByTestId("set-title").fill("Tuščias rinkinys");
        page.getByTestId("set-create").click();
        page.getByTestId("publish-rights").check();
        selectCatalog(page, "Matematinė analizė", "Ribos", "Mokymosi kortelės");
        page.getByTestId("publish-submit").click();
        assertThat(page.getByTestId("flash-error")).hasText("Rinkiniui paskelbti reikia bent vienos kortelės.");

        page.getByTestId("add-card").click();
        assertThat(page.getByTestId("flash-error")).hasText("Kortelė turi turėti klausimą ir atsakymą.");
    }
}
