package lt.vgtu.konspektai.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import com.microsoft.playwright.Download;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.FilePayload;
import com.microsoft.playwright.options.SelectOption;

import org.junit.jupiter.api.Test;

/** PA3–PA6: įkėlimas su patikromis, paieška ir filtrai, peržiūra ir atsisiuntimas, vertinimas, komentarai. */
class MaterialE2eTest extends E2eSupport {

    @Test
    void uploadedMaterialCanBeFoundFilteredAndDownloaded() throws Exception {
        Page author = newPage();
        registerAndLogin(author, "uploader", "Įkėlėjas");
        String unique = "Normalizacijos-" + System.nanoTime();
        String path = uploadMaterial(author, unique + " santrauka", "normalizacija.txt", "1NF, 2NF, 3NF ir BCNF.");
        assertThat(author.getByTestId("material-status")).hasText("Paskelbta");

        Page reader = newPage();
        registerAndLogin(reader, "searcher", "Ieškotojas");
        reader.navigate("/materials");
        reader.getByTestId("search-q").fill(unique);
        reader.getByTestId("search-submit").click();
        assertThat(reader.getByTestId("result")).hasCount(1);
        assertThat(reader.getByTestId("result")).containsText("VILNIUS TECH › Programų inžinerija › Duomenų bazės › SQL");

        // Filtras pagal kitą dalyką – rezultatų nėra, rodomas aiškus pranešimas.
        reader.locator("#universityId").selectOption(new SelectOption().setLabel(UNIVERSITY));
        reader.locator("#programId").selectOption(new SelectOption().setLabel(PROGRAM));
        reader.locator("#subjectId").selectOption(new SelectOption().setLabel("Matematinė analizė"));
        reader.getByTestId("search-submit").click();
        assertThat(reader.getByTestId("no-results")).isVisible();

        // Filtras pagal teisingą dalyką ir tipą.
        reader.locator("#subjectId").selectOption(new SelectOption().setLabel(SUBJECT));
        reader.locator("#typeId").selectOption(new SelectOption().setLabel(TYPE));
        reader.getByTestId("search-submit").click();
        assertThat(reader.getByTestId("result")).hasCount(1);

        reader.getByTestId("result").locator("a.title").click();
        assertThat(reader).hasURL(java.util.regex.Pattern.compile(".*" + path + "$"));
        Download download = reader.waitForDownload(() -> reader.getByTestId("download").click());
        assertThat(download.suggestedFilename()).isEqualTo("normalizacija.txt");
        assertThat(Files.readString(download.path(), StandardCharsets.UTF_8)).isEqualTo("1NF, 2NF, 3NF ir BCNF.");
    }

    @Test
    void uploadIsValidated() {
        Page page = newPage();
        registerAndLogin(page, "validate", "Tikrintojas");

        // Be failo
        page.navigate("/materials/new");
        page.getByTestId("upload-title").fill("Be failo");
        selectCatalog(page, SUBJECT, TOPIC, TYPE);
        page.getByTestId("upload-rights").check();
        page.getByTestId("upload-submit").click();
        assertThat(page.getByTestId("flash-error")).hasText("Pasirinkite failą.");

        // Neleidžiamas formatas
        upload(page, "programa.exe", "MZ\u0090\u0000".getBytes(StandardCharsets.ISO_8859_1), true);
        assertThat(page.getByTestId("flash-error")).containsText("Neleidžiamas failo formatas");

        // Antivirusinė patikra (EICAR testinis parašas, sudedamas vykdymo metu)
        String eicar = String.join("", "X5O!P%@AP[4\\PZX54(P^)7CC)7}$", "EICAR-STANDARD-ANTIVIRUS-", "TEST-FILE!$H+H*");
        upload(page, "virusas.txt", eicar.getBytes(StandardCharsets.US_ASCII), true);
        assertThat(page.getByTestId("flash-error")).hasText("Failas neperėjo antivirusinės patikros ir buvo atmestas.");

        // Nepatvirtintos teisės
        upload(page, "geras.txt", "turinys".getBytes(StandardCharsets.UTF_8), false);
        assertThat(page.getByTestId("flash-error")).hasText("Patvirtinkite, kad turite teisę dalintis šiuo turiniu.");
    }

    private void upload(Page page, String name, byte[] bytes, boolean rights) {
        page.navigate("/materials/new");
        page.getByTestId("upload-file").setInputFiles(new FilePayload(name, "application/octet-stream", bytes));
        page.getByTestId("upload-title").fill("Bandymas " + name);
        selectCatalog(page, SUBJECT, TOPIC, TYPE);
        if (rights) {
            page.getByTestId("upload-rights").check();
        }
        page.getByTestId("upload-submit").click();
    }

    @Test
    void materialCanBeRatedAndCommented() {
        Page author = newPage();
        registerAndLogin(author, "rated", "Vertinamas");
        String path = uploadMaterial(author, "Vertinama medžiaga " + System.nanoTime(), "sql.txt", "SELECT * FROM t;");
        assertThat(author.getByTestId("rating-score")).hasCount(0); // savo medžiagos vertinti negalima

        Page reader = newPage();
        registerAndLogin(reader, "rater", "Vertintojas");
        reader.navigate(path);
        reader.getByTestId("rating-score").selectOption("4");
        reader.getByTestId("rating-submit").click();
        assertThat(reader.getByTestId("flash-success")).hasText("Įvertinimas išsaugotas.");
        assertThat(reader.getByTestId("rating-avg")).hasText("4,0");
        assertThat(reader.getByTestId("rating-count")).hasText("1");

        // Pakartotinis vertinimas pakeičia, o ne prideda naują
        reader.getByTestId("rating-score").selectOption("2");
        reader.getByTestId("rating-submit").click();
        assertThat(reader.getByTestId("rating-avg")).hasText("2,0");
        assertThat(reader.getByTestId("rating-count")).hasText("1");

        reader.getByTestId("comment-submit").click();
        assertThat(reader.getByTestId("flash-error")).hasText("Komentaras negali būti tuščias.");
        reader.getByTestId("comment-body").fill("Labai naudinga, ačiū!");
        reader.getByTestId("comment-submit").click();
        assertThat(reader.getByTestId("comment")).hasCount(1);
        assertThat(reader.getByTestId("comment")).containsText("Labai naudinga, ačiū!");

        reader.getByTestId("comment-delete").click();
        confirm(reader);
        assertThat(reader.getByTestId("flash-success")).hasText("Komentaras pašalintas.");
        assertThat(reader.getByTestId("comment")).hasCount(0);
    }

    @Test
    void authorCanEditAndRemoveMaterial() {
        Page author = newPage();
        registerAndLogin(author, "editor", "Redaguotojas");
        String path = uploadMaterial(author, "Pradinis pavadinimas " + System.nanoTime(), "a.txt", "tekstas");
        author.getByTestId("edit-material").click();
        author.getByTestId("edit-title").fill("Pakeistas pavadinimas");
        author.getByTestId("edit-save").click();
        assertThat(author.getByTestId("material-title")).hasText("Pakeistas pavadinimas");

        Page other = newPage();
        registerAndLogin(other, "notowner", "Svetimas");
        other.navigate(path);
        assertThat(other.getByTestId("edit-material")).hasCount(0);

        author.getByTestId("delete-material").click();
        confirm(author);
        assertThat(author.getByTestId("flash-success")).hasText("Medžiaga pašalinta.");
        assertErrorPage(other, path, 404);
    }
}
