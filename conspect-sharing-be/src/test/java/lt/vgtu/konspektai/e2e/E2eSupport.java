package lt.vgtu.konspektai.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.FilePayload;
import com.microsoft.playwright.options.SelectOption;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

/**
 * Bendra „end-to-end“ testų infrastruktūra: paleidžiama visa programa atsitiktiniame prievade
 * (įterptinė H2 DB), o naudotojo veiksmai atliekami tikroje Chrome naršyklėje per Playwright.
 * Kiekvienas testas naudoja unikalius el. pašto adresus, todėl testai vienas kitam netrukdo.
 */
@Import(UiTestConfig.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:e2e;DB_CLOSE_DELAY=-1;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH",
        "app.storage.dir=target/e2e-files",
        "app.admin.email=" + E2eSupport.ADMIN_EMAIL,
        "app.admin.password=" + E2eSupport.ADMIN_PASSWORD,
        "app.reminders.enabled=false",
        // sąsają testuose pateikia tas pats serveris (UiTestConfig)
        "app.ui-url=http://localhost:${local.server.port}",
        "app.dev-mailbox=true"
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class E2eSupport {

    static final String ADMIN_EMAIL = "admin@e2e.local";
    static final String ADMIN_PASSWORD = "AdminSlaptazodis1";
    static final String PASSWORD = "Slaptazodis1";

    static final String UNIVERSITY = "VILNIUS TECH";
    static final String PROGRAM = "Programų inžinerija";
    static final String SUBJECT = "Duomenų bazės";
    static final String TOPIC = "SQL";
    static final String TYPE = "Konspektas";

    @LocalServerPort
    protected int port;

    private Playwright playwright;
    private Browser browser;
    private final List<BrowserContext> contexts = new ArrayList<>();

    record User(String email, String name, String password) {
    }

    @BeforeAll
    void launchBrowser() {
        playwright = Playwright.create();
        boolean headless = !"false".equalsIgnoreCase(System.getenv("E2E_HEADLESS"));
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setChannel("chrome").setHeadless(headless));
        PlaywrightAssertions.setDefaultAssertionTimeout(10_000);
    }

    @AfterAll
    void closeBrowser() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @AfterEach
    void closeContexts() {
        contexts.forEach(BrowserContext::close);
        contexts.clear();
    }

    /** Nauja izoliuota naršyklės sesija (atskiri slapukai) – kaip atskiras vartotojas. */
    protected Page newPage() {
        BrowserContext context = browser.newContext(new Browser.NewContextOptions()
                .setBaseURL("http://localhost:" + port)
                .setLocale("lt-LT")
                .setTimezoneId("Europe/Vilnius")
                .setAcceptDownloads(true));
        context.setDefaultTimeout(15_000);
        contexts.add(context);
        Page page = context.newPage();
        page.onDialog(dialog -> dialog.accept()); // patvirtinimo langai („Ar tikrai…?“)
        return page;
    }

    protected static String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8) + "@stud.vilniustech.lt";
    }

    // ----- Paskyros -----

    protected void fillRegistration(Page page, String email, String name, String password) {
        page.navigate("/register");
        page.getByTestId("reg-email").fill(email);
        page.getByTestId("reg-name").fill(name);
        page.getByTestId("reg-password").fill(password);
        page.getByTestId("reg-university").selectOption(new SelectOption().setLabel(UNIVERSITY));
        page.getByTestId("reg-program").selectOption(new SelectOption().setLabel(PROGRAM));
        page.getByTestId("reg-submit").click();
    }

    /** Užregistruoja studentą, patvirtina el. paštą per kūrimo pašto dėžutę ir prijungia. */
    protected User registerAndLogin(Page page, String prefix, String name) {
        User user = new User(uniqueEmail(prefix), name, PASSWORD);
        fillRegistration(page, user.email(), user.name(), user.password());
        assertThat(page.getByTestId("message")).containsText("Patvirtinkite el. pašto adresą");
        page.navigate(lastEmailLink(page, user.email()));
        assertThat(page.getByTestId("flash-success")).containsText("El. pašto adresas patvirtintas");
        login(page, user.email(), user.password());
        assertThat(page.getByTestId("nav-account")).hasText(name);
        return user;
    }

    protected void login(Page page, String email, String password) {
        page.navigate("/login");
        page.getByTestId("login-email").fill(email);
        page.getByTestId("login-password").fill(password);
        page.getByTestId("login-submit").click();
    }

    protected Page adminPage() {
        Page page = newPage();
        login(page, ADMIN_EMAIL, ADMIN_PASSWORD);
        assertThat(page.locator(".admin-link")).isVisible();
        return page;
    }

    protected String lastEmailLink(Page page, String to) {
        page.navigate("/dev/mailbox?to=" + URLEncoder.encode(to, StandardCharsets.UTF_8));
        return page.getByTestId("email-link").first().getAttribute("href");
    }

    protected Locator emailsWithSubject(Page page, String to, String subjectPart) {
        page.navigate("/dev/mailbox?to=" + URLEncoder.encode(to, StandardCharsets.UTF_8));
        return page.getByTestId("email-subject").filter(new Locator.FilterOptions().setHasText(subjectPart));
    }

    // ----- Medžiaga -----

    protected void selectCatalog(Page page, String subject, String topic, String type) {
        page.locator("#universityId").selectOption(new SelectOption().setLabel(UNIVERSITY));
        page.locator("#programId").selectOption(new SelectOption().setLabel(PROGRAM));
        page.locator("#subjectId").selectOption(new SelectOption().setLabel(subject));
        page.locator("#topicId").selectOption(new SelectOption().setLabel(topic));
        page.locator("#typeId").selectOption(new SelectOption().setLabel(type));
    }

    /** Įkelia tekstinį failą su pilna metainformacija; grąžina medžiagos URL kelią. */
    protected String uploadMaterial(Page page, String title, String fileName, String content) {
        page.navigate("/materials/new");
        page.getByTestId("upload-file").setInputFiles(
                new FilePayload(fileName, "text/plain", content.getBytes(StandardCharsets.UTF_8)));
        page.getByTestId("upload-title").fill(title);
        page.getByTestId("upload-description").fill("Aprašymas: " + title);
        selectCatalog(page, SUBJECT, TOPIC, TYPE);
        page.getByTestId("upload-rights").check();
        page.getByTestId("upload-submit").click();
        assertThat(page.getByTestId("flash-success")).hasText("Medžiaga paskelbta.");
        assertThat(page.getByTestId("material-title")).hasText(title);
        return java.net.URI.create(page.url()).getPath();
    }

    /** Patvirtina veiksmą programos patvirtinimo dialoge („Ar tikrai…?“). */
    protected void confirm(Page page) {
        page.getByTestId("confirm-ok").click();
    }

    /** SPA visada grąžina index.html, todėl klaidos kodas tikrinamas klaidos puslapyje. */
    protected void assertErrorPage(Page page, String path, int status) {
        page.navigate(path);
        assertThat(page.getByTestId("error-status")).hasText(String.valueOf(status));
    }

    /** Laukia, kol redaktorius prisijungs prie bendro redagavimo kanalo ir išsaugos pakeitimus. */
    protected void waitSaved(Page page) {
        assertThat(page.getByTestId("save-status")).hasText("Visi pakeitimai išsaugoti");
    }
}
