package lt.vgtu.konspektai.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;

import org.junit.jupiter.api.Test;

/** PA7, PA15, 13FR, 14FR: pranešimai apie turinį, administratoriaus sprendimai, vartotojų ir klasifikatorių valdymas. */
class ModerationE2eTest extends E2eSupport {

    private static Locator rowWith(Page page, String testId, String text) {
        return page.getByTestId(testId).filter(new Locator.FilterOptions().setHasText(text));
    }

    @Test
    void reportedMaterialIsRemovedByAdminDecision() {
        Page author = newPage();
        registerAndLogin(author, "reported", "Pažeidėjas");
        String title = "Nukopijuotas vadovėlis " + System.nanoTime();
        String path = uploadMaterial(author, title, "kopija.txt", "Svetimas turinys");

        Page reporter = newPage();
        registerAndLogin(reporter, "reporter", "Pranešėja");
        reporter.navigate(path);
        reporter.getByTestId("report-toggle").click();
        reporter.getByTestId("report-submit").click();
        assertThat(reporter.getByTestId("flash-error")).hasText("Nurodykite pranešimo priežastį.");

        reporter.getByTestId("report-toggle").click();
        reporter.getByTestId("report-reason").selectOption("COPYRIGHT");
        reporter.getByTestId("report-explanation").fill("Tai skenuotas vadovėlis.");
        reporter.getByTestId("report-submit").click();
        assertThat(reporter.getByTestId("flash-success")).hasText("Pranešimas pateiktas administratoriui.");
        // Pranešimas savaime medžiagos nepašalina
        assertThat(reporter.getByTestId("material-status")).hasText("Paskelbta");

        Page admin = adminPage();
        admin.navigate("/admin/reports");
        rowWith(admin, "pending-report", title).getByTestId("open-report").click();
        assertThat(admin.getByTestId("report-target")).containsText(title);

        admin.getByTestId("decision-REMOVE").check();
        admin.getByTestId("decision-reason").fill("Autorių teisių pažeidimas.");
        admin.getByTestId("decision-submit").click();
        assertThat(admin.getByTestId("flash-error")).hasText("Pašalinimą reikia patvirtinti pažymint langelį.");

        admin.getByTestId("decision-REMOVE").check();
        admin.getByTestId("decision-reason").fill("Autorių teisių pažeidimas.");
        admin.getByTestId("confirm-removal").check();
        admin.getByTestId("decision-submit").click();
        assertThat(admin.getByTestId("flash-success")).hasText("Sprendimas užregistruotas.");
        assertThat(rowWith(admin, "resolved-report", title).getByTestId("resolved-decision")).hasText("Pašalinti");

        // Medžiaga nebepasiekiama, pranešėjas informuotas, veiksmas žurnale
        assertErrorPage(reporter, path, 404);
        assertThat(reporter.getByTestId("error-message")).hasText("Medžiaga nebepasiekiama.");
        reporter.navigate("/notifications");
        assertThat(reporter.getByTestId("notification").first()).containsText("Sprendimas: Pašalinti");

        admin.navigate("/admin/audit");
        assertThat(rowWith(admin, "audit-row", "Autorių teisių pažeidimas.").getByTestId("audit-action")).hasText("REPORT_REMOVE");
    }

    @Test
    void inaccurateGroupAssessmentReportIsForwardedToAuthor() {
        Page author = newPage();
        registerAndLogin(author, "asauthor", "Įvedusi Studentė");
        Page member = newPage();
        registerAndLogin(member, "asmember", "Pastabus Narys");
        for (Page p : new Page[]{author, member}) {
            p.navigate("/groups");
            p.locator("tr[data-group='PRIf-23/2'] [data-testid=group-join]").click();
        }
        String title = "Projekto gynimas " + System.nanoTime();
        author.navigate("/calendar");
        author.getByTestId("as-title").fill(title);
        author.getByTestId("as-subject").selectOption(new SelectOption().setLabel(SUBJECT));
        author.getByTestId("as-due").fill(LocalDateTime.now(ZoneId.of("Europe/Vilnius")).plusDays(5)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        author.getByTestId("as-group").check();
        author.getByTestId("as-group-id").selectOption(new SelectOption().setLabel("PRIf-23/2"));
        author.getByTestId("as-submit").click();
        assertThat(author.getByTestId("as-heading")).hasText(title);
        String path = java.net.URI.create(author.url()).getPath();

        member.navigate(path);
        member.getByTestId("report-toggle").click();
        member.getByTestId("report-reason").selectOption("INACCURATE");
        member.getByTestId("report-submit").click();
        assertThat(member.getByTestId("flash-success")).hasText("Pranešimas pateiktas administratoriui.");

        Page admin = adminPage();
        admin.navigate("/admin/reports");
        rowWith(admin, "pending-report", title).getByTestId("open-report").click();
        admin.getByTestId("decision-FORWARD").check();
        admin.getByTestId("decision-reason").fill("Neteisinga data");
        admin.getByTestId("decision-submit").click();
        assertThat(admin.getByTestId("flash-success")).hasText("Sprendimas užregistruotas.");

        author.navigate("/notifications");
        assertThat(author.getByTestId("notification").first()).containsText("Gautas pranešimas apie netikslų atsiskaitymą");
    }

    @Test
    void adminBlocksAndUnblocksUser() {
        Page student = newPage();
        User user = registerAndLogin(student, "blocked", "Blokuojamas");
        student.getByTestId("logout").click();

        Page admin = adminPage();
        admin.navigate("/admin/users");
        Locator row = admin.locator("tr[data-email='" + user.email() + "']");
        row.getByTestId("block-reason").fill("Pakartotinai skelbė netinkamą turinį");
        row.getByTestId("block").click();
        assertThat(admin.getByTestId("flash-success")).hasText("Paskyra užblokuota.");
        assertThat(admin.locator("tr[data-email='" + user.email() + "']").getByTestId("user-status")).hasText("BLOCKED");

        login(student, user.email(), PASSWORD);
        assertThat(student.getByTestId("flash-error")).hasText("Jūsų paskyra užblokuota. Kreipkitės į administratorių.");

        admin.locator("tr[data-email='" + user.email() + "']").getByTestId("unblock").click();
        assertThat(admin.getByTestId("flash-success")).hasText("Paskyra atblokuota.");
        login(student, user.email(), PASSWORD);
        assertThat(student.getByTestId("nav-account")).hasText("Blokuojamas");

        admin.navigate("/admin/audit");
        assertThat(rowWith(admin, "audit-row", "Pakartotinai skelbė netinkamą turinį").getByTestId("audit-action"))
                .hasText("USER_BLOCKED");
    }

    @Test
    void adminManagesCatalogAndUsedCategoriesAreProtected() {
        Page admin = adminPage();
        admin.navigate("/admin/catalog");
        String topic = "Transakcijos " + System.nanoTime();
        Locator topics = admin.locator("section[data-kind=TOPIC]");
        topics.getByTestId("catalog-parent").selectOption(new SelectOption().setLabel(SUBJECT));
        topics.getByTestId("catalog-name").fill(topic);
        topics.getByTestId("catalog-add").click();
        assertThat(admin.getByTestId("flash-success")).containsText("sukurtas");

        // Nauja tema iškart prieinama įkeliant medžiagą
        Page student = newPage();
        registerAndLogin(student, "catalog", "Katalogo Naudotojas");
        uploadMaterialWithTopic(student, topic);

        // Naudojamos temos pašalinti negalima
        admin.navigate("/admin/catalog");
        admin.locator("section[data-kind=TOPIC] li[data-name='" + topic + "'] [data-testid=catalog-delete]").click();
        confirm(admin);
        assertThat(admin.getByTestId("flash-error")).containsText("Kategorija naudojama");

        // Nenaudojamą – galima
        String unused = "Nereikalinga tema " + System.nanoTime();
        topics = admin.locator("section[data-kind=TOPIC]");
        topics.getByTestId("catalog-parent").selectOption(new SelectOption().setLabel(SUBJECT));
        topics.getByTestId("catalog-name").fill(unused);
        topics.getByTestId("catalog-add").click();
        admin.locator("section[data-kind=TOPIC] li[data-name='" + unused + "'] [data-testid=catalog-delete]").click();
        confirm(admin);
        assertThat(admin.getByTestId("flash-success")).hasText("Įrašas pašalintas.");
    }

    private void uploadMaterialWithTopic(Page page, String topic) {
        page.navigate("/materials/new");
        page.getByTestId("upload-file").setInputFiles(new com.microsoft.playwright.options.FilePayload(
                "t.txt", "text/plain", "BEGIN; COMMIT;".getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        page.getByTestId("upload-title").fill("Transakcijų pavyzdžiai");
        selectCatalog(page, SUBJECT, topic, TYPE);
        page.getByTestId("upload-rights").check();
        page.getByTestId("upload-submit").click();
        assertThat(page.getByTestId("flash-success")).hasText("Medžiaga paskelbta.");
    }
}
