package lt.vgtu.konspektai.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import org.junit.jupiter.api.Test;

/** PA8–PA10: konspekto kūrimas, bendraautorių kvietimas, bendras redagavimas realiu laiku, paskelbimas. */
class NotesE2eTest extends E2eSupport {

    private String createNote(Page page, String title) {
        page.navigate("/notes");
        page.getByTestId("note-title").fill(title);
        page.getByTestId("note-create").click();
        assertThat(page.getByTestId("note-heading")).hasText(title);
        waitSaved(page);
        return java.net.URI.create(page.url()).getPath();
    }

    private static void typeAtEnd(Page page, String text) {
        Locator area = page.getByTestId("note-content");
        area.click();
        page.keyboard().press("Control+End");
        page.keyboard().type(text);
    }

    @Test
    void coAuthorsEditTheSameNoteInRealTime() {
        Page alice = newPage();
        registerAndLogin(alice, "alice", "Alė");
        Page bob = newPage();
        User bobUser = registerAndLogin(bob, "bob", "Bronius");

        String path = createNote(alice, "Bendras SQL konspektas");
        alice.getByTestId("invite-email").fill(bobUser.email());
        alice.getByTestId("invite-submit").click();
        assertThat(alice.getByTestId("flash-success")).hasText("Bendraautoris pakviestas.");
        assertThat(alice.getByTestId("coauthor")).containsText("Bronius");

        // Pakviestasis gauna pranešimą platformoje ir el. laišką
        bob.navigate("/notifications");
        assertThat(bob.getByTestId("notification").first()).containsText("pakvietė jus redaguoti konspektą");
        assertThat(emailsWithSubject(bob, bobUser.email(), "Kvietimas redaguoti konspektą")).hasCount(1);

        alice.navigate(path);
        waitSaved(alice);
        bob.navigate(path);
        waitSaved(bob);
        assertThat(alice.getByTestId("presence")).containsText("Bronius");
        assertThat(bob.getByTestId("presence")).containsText("Alė");

        // Alės pakeitimas iš karto matomas Broniui
        typeAtEnd(alice, "SELECT vardas FROM studentai;");
        waitSaved(alice);
        assertThat(bob.getByTestId("note-content")).hasValue("SELECT vardas FROM studentai;");

        // Ir atvirkščiai
        typeAtEnd(bob, "\nWHERE kursas = 2;");
        waitSaved(bob);
        assertThat(alice.getByTestId("note-content")).hasValue("SELECT vardas FROM studentai;\nWHERE kursas = 2;");

        // Lygiagretūs pakeitimai skirtingose vietose suderinami, abu redaktoriai sutampa
        Locator aliceArea = alice.getByTestId("note-content");
        Locator bobArea = bob.getByTestId("note-content");
        aliceArea.click();
        alice.keyboard().press("Control+Home");
        bobArea.click();
        bob.keyboard().press("Control+End");
        for (int i = 0; i < 5; i++) {
            alice.keyboard().type("A");
            bob.keyboard().type("B");
        }
        waitSaved(alice);
        waitSaved(bob);
        String expected = "AAAAASELECT vardas FROM studentai;\nWHERE kursas = 2;BBBBB";
        assertThat(aliceArea).hasValue(expected);
        assertThat(bobArea).hasValue(expected);

        // Turinys išsaugotas serveryje
        Page reload = newPage();
        login(reload, bobUser.email(), PASSWORD);
        assertThat(reload.getByTestId("nav-account")).hasText("Bronius");
        reload.navigate(path);
        waitSaved(reload);
        assertThat(reload.getByTestId("note-content")).hasValue(expected);
    }

    @Test
    void revokedCoAuthorLosesAccessImmediately() {
        Page alice = newPage();
        registerAndLogin(alice, "owner", "Savininkė");
        Page bob = newPage();
        User bobUser = registerAndLogin(bob, "revoked", "Atšauktasis");

        String path = createNote(alice, "Privatus konspektas");
        alice.getByTestId("invite-email").fill(bobUser.email());
        alice.getByTestId("invite-submit").click();
        bob.navigate(path);
        waitSaved(bob);

        alice.getByTestId("revoke").click();
        confirm(alice);
        assertThat(alice.getByTestId("flash-success")).hasText("Redagavimo teisė atšaukta.");

        assertThat(bob.getByTestId("save-status")).hasText("Jūsų redagavimo teisė atšaukta.");
        assertThat(bob.getByTestId("note-content")).isDisabled();
        assertErrorPage(bob, path, 403);
    }

    @Test
    void outsiderCannotOpenDraftNote() {
        Page alice = newPage();
        registerAndLogin(alice, "drafter", "Juodraštininkė");
        String path = createNote(alice, "Slaptas juodraštis");

        Page outsider = newPage();
        registerAndLogin(outsider, "outsider", "Pašalinis");
        assertErrorPage(outsider, path, 403);
        assertErrorPage(outsider, path.replace("/notes/", "/materials/"), 404);
    }

    @Test
    void publishedNoteIsRenderedFromMarkdown() {
        Page alice = newPage();
        registerAndLogin(alice, "publisher", "Skelbėja");
        createNote(alice, "Normalizacija");

        alice.getByTestId("publish-rights").check();
        selectCatalog(alice, SUBJECT, "Normalizacija", "Santrauka");
        alice.getByTestId("publish-submit").click();
        assertThat(alice.getByTestId("flash-error")).hasText("Tuščio konspekto paskelbti negalima.");

        typeAtEnd(alice, "# Normalios formos\n\n**1NF** – atominės reikšmės.\n\n<script>alert(1)</script>");
        waitSaved(alice);
        alice.getByTestId("preview-toggle").click();
        assertThat(alice.getByTestId("note-preview").locator("h1")).hasText("Normalios formos");

        alice.getByTestId("publish-rights").check();
        selectCatalog(alice, SUBJECT, "Normalizacija", "Santrauka");
        alice.getByTestId("publish-submit").click();
        assertThat(alice.getByTestId("flash-success")).hasText("Konspektas paskelbtas.");
        String path = java.net.URI.create(alice.url()).getPath();

        Page reader = newPage();
        registerAndLogin(reader, "notereader", "Skaitytoja");
        reader.navigate(path);
        assertThat(reader.getByTestId("material-content").locator("h1")).hasText("Normalios formos");
        assertThat(reader.getByTestId("material-content").locator("strong")).hasText("1NF");
        assertThat(reader.getByTestId("material-content").locator("script")).hasCount(0);
    }
}
