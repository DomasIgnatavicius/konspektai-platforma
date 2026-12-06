package lt.vgtu.konspektai.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;

import com.microsoft.playwright.Download;
import com.microsoft.playwright.Page;

import org.junit.jupiter.api.Test;

/** PA1, PA2, U3–U7: registracija, el. pašto patvirtinimas, prisijungimas, atkūrimas, profilis, ištrynimas. */
class AccountE2eTest extends E2eSupport {

    @Test
    void registrationRequiresEmailVerificationBeforeLogin() {
        Page page = newPage();
        String email = uniqueEmail("ona");
        fillRegistration(page, email, "Ona Onaitė", PASSWORD);
        assertThat(page.getByTestId("message")).containsText(email);

        login(page, email, PASSWORD);
        assertThat(page.getByTestId("flash-error")).containsText("El. pašto adresas dar nepatvirtintas");

        page.navigate(lastEmailLink(page, email));
        assertThat(page.getByTestId("flash-success")).containsText("El. pašto adresas patvirtintas");
        login(page, email, PASSWORD);
        assertThat(page).hasURL(java.util.regex.Pattern.compile(".*/materials$"));
        assertThat(page.getByTestId("nav-account")).hasText("Ona Onaitė");

        page.getByTestId("logout").click();
        assertThat(page.getByTestId("flash-success")).hasText("Atsijungėte.");
        page.navigate("/materials");
        assertThat(page).hasURL(java.util.regex.Pattern.compile(".*/login$"));
    }

    @Test
    void verificationEmailCanBeResentFromLoginError() {
        Page page = newPage();
        String email = uniqueEmail("resend");
        fillRegistration(page, email, "Pakartotinis Laiškas", PASSWORD);
        assertThat(page.getByTestId("message")).containsText(email);

        login(page, email, PASSWORD);
        assertThat(page.getByTestId("flash-error")).containsText("El. pašto adresas dar nepatvirtintas");
        page.getByTestId("resend-verification").click();
        assertThat(page.getByTestId("flash-success"))
                .hasText("Jei paskyra dar nepatvirtinta, išsiuntėme naują patvirtinimo nuorodą.");
        assertThat(emailsWithSubject(page, email, "Patvirtinkite el. pašto adresą")).hasCount(2);

        // naujausia nuoroda patvirtina paskyrą
        page.navigate(lastEmailLink(page, email));
        assertThat(page.getByTestId("flash-success")).containsText("El. pašto adresas patvirtintas");
        login(page, email, PASSWORD);
        assertThat(page.getByTestId("nav-account")).hasText("Pakartotinis Laiškas");
    }

    @Test
    void registrationValidatesPasswordAndDuplicateEmail() {
        Page page = newPage();
        String email = uniqueEmail("dup");
        fillRegistration(page, email, "Jonas", "trumpas");
        assertThat(page.getByTestId("flash-error")).hasText("Slaptažodis turi būti bent 8 simbolių.");

        fillRegistration(page, email, "Jonas", PASSWORD);
        assertThat(page.getByTestId("message")).isVisible();
        fillRegistration(page, email.toUpperCase(), "Jonas", PASSWORD);
        assertThat(page.getByTestId("flash-error")).hasText("Šis el. pašto adresas jau užregistruotas.");
    }

    @Test
    void wrongPasswordIsRejected() {
        Page page = newPage();
        User user = registerAndLogin(page, "wrong", "Petras");
        page.getByTestId("logout").click();
        login(page, user.email(), "neteisingas123");
        assertThat(page.getByTestId("flash-error")).hasText("Neteisingas el. pašto adresas arba slaptažodis.");
    }

    @Test
    void passwordCanBeResetViaEmailLink() {
        Page page = newPage();
        User user = registerAndLogin(page, "reset", "Rūta");
        page.getByTestId("logout").click();

        page.navigate("/password/forgot");
        page.getByTestId("forgot-email").fill(user.email());
        page.getByTestId("forgot-submit").click();
        assertThat(page.getByTestId("message")).containsText("išsiuntėme slaptažodžio atkūrimo nuorodą");

        page.navigate(lastEmailLink(page, user.email()));
        page.getByTestId("reset-password").fill("NaujasSlaptazodis9");
        page.getByTestId("reset-submit").click();
        assertThat(page.getByTestId("flash-success")).containsText("Slaptažodis pakeistas");

        login(page, user.email(), PASSWORD);
        assertThat(page.getByTestId("flash-error")).isVisible();
        login(page, user.email(), "NaujasSlaptazodis9");
        assertThat(page.getByTestId("nav-account")).hasText("Rūta");
    }

    @Test
    void profileUpdateAndPersonalDataExport() throws Exception {
        Page page = newPage();
        User user = registerAndLogin(page, "profile", "Lukas");
        page.navigate("/account");
        page.getByTestId("profile-name").fill("Lukas Lukaitis");
        page.getByTestId("profile-timezone").selectOption("Europe/London");
        page.getByTestId("profile-save").click();
        assertThat(page.getByTestId("flash-success")).hasText("Profilis atnaujintas.");
        assertThat(page.getByTestId("nav-account")).hasText("Lukas Lukaitis");

        Download download = page.waitForDownload(() -> page.getByTestId("export-data").click());
        assertThat(download.suggestedFilename()).isEqualTo("mano-duomenys.json");
        String json = Files.readString(download.path());
        assertThat(json).contains(user.email()).contains("Lukas Lukaitis").contains("Europe/London");
    }

    @Test
    void deletedAccountIsAnonymisedButMaterialStays() {
        Page author = newPage();
        User user = registerAndLogin(author, "deleted", "Trinamas Autorius");
        String path = uploadMaterial(author, "Trinamo autoriaus SQL konspektas", "sql.txt", "SELECT 1;");

        author.navigate("/account");
        author.getByTestId("delete-password").fill(PASSWORD);
        author.getByTestId("delete-account").click();
        confirm(author);
        assertThat(author.getByTestId("flash-success")).hasText("Paskyra ištrinta, asmens duomenys pašalinti.");

        login(author, user.email(), PASSWORD);
        assertThat(author.getByTestId("flash-error")).isVisible();

        Page reader = newPage();
        registerAndLogin(reader, "reader", "Skaitytojas");
        reader.navigate(path);
        assertThat(reader.getByTestId("material-author")).hasText("Ištrintas vartotojas");
    }

    @Test
    void accessControlIsEnforcedOnServer() {
        Page anonymous = newPage();
        anonymous.navigate("/materials/mine");
        assertThat(anonymous).hasURL(java.util.regex.Pattern.compile(".*/login$"));

        Page student = newPage();
        registerAndLogin(student, "student", "Studentas");
        assertThat(student.locator(".admin-link")).hasCount(0);
        assertErrorPage(student, "/admin/users", 403);
    }
}
