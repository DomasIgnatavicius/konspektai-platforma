package lt.vgtu.konspektai.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import lt.vgtu.konspektai.assessments.service.ReminderDispatcher;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * PA12–PA14: grupės ir asmeniniai atsiskaitymai kalendoriuje, priminimų nustatymai ir išsiuntimas.
 * Priminimų planuoklis testuose išjungtas – siuntimas paleidžiamas tiesiogiai, kad testas būtų deterministinis.
 */
class AssessmentsE2eTest extends E2eSupport {

    private static final ZoneId VILNIUS = ZoneId.of("Europe/Vilnius");
    private static final String GROUP = "PRIf-23/1";

    @Autowired
    ReminderDispatcher dispatcher;

    @Autowired
    Clock clock;

    private void joinGroup(Page page, String group) {
        page.navigate("/groups");
        page.locator("tr[data-group='" + group + "'] [data-testid=group-join]").click();
        assertThat(page.getByTestId("flash-success")).hasText("Prisijungėte prie grupės.");
    }

    private String createAssessment(Page page, String title, LocalDateTime due, String group) {
        page.navigate("/calendar");
        page.getByTestId("as-title").fill(title);
        page.getByTestId("as-subject").selectOption(new SelectOption().setLabel(SUBJECT));
        page.getByTestId("as-due").fill(due.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        if (group != null) {
            page.getByTestId("as-group").check();
            page.getByTestId("as-group-id").selectOption(new SelectOption().setLabel(group));
        }
        page.getByTestId("as-submit").click();
        assertThat(page.getByTestId("flash-success")).hasText("Atsiskaitymas išsaugotas.");
        return java.net.URI.create(page.url()).getPath();
    }

    @Test
    void groupAssessmentIsSharedAndReminderSentOncePerVersion() {
        Page alice = newPage();
        registerAndLogin(alice, "groupauthor", "Grupės Seniūnė");
        Page bob = newPage();
        User bobUser = registerAndLogin(bob, "groupmember", "Grupės Narys");
        joinGroup(alice, GROUP);
        joinGroup(bob, GROUP);

        LocalDateTime due = LocalDateTime.now(clock.withZone(VILNIUS)).plusHours(3).withSecond(0).withNano(0);
        String title = "Duomenų bazių kontrolinis " + System.nanoTime();
        String path = createAssessment(alice, title, due, GROUP);
        assertThat(alice.getByTestId("as-due-display")).hasText(due.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));

        // Kitas grupės narys mato atsiskaitymą savo kalendoriuje
        bob.navigate("/calendar?month=" + due.toLocalDate().toString().substring(0, 7));
        assertThat(bob.getByTestId("entry").filter(new com.microsoft.playwright.Locator.FilterOptions().setHasText(title)))
                .hasCount(1);
        bob.navigate(path);
        assertThat(bob.getByTestId("as-heading")).hasText(title);
        assertThat(bob.getByTestId("as-edit-save")).hasCount(0); // redaguoti gali tik autorius

        // Numatytasis priminimas – prieš 24 val. abiem kanalais; siuntimas idempotentiškas
        dispatcher.dispatch(clock.instant());
        dispatcher.dispatch(clock.instant());
        assertThat(emailsWithSubject(bob, bobUser.email(), title)).hasCount(1);
        bob.navigate("/notifications");
        assertThat(bob.getByTestId("notification").filter(new com.microsoft.playwright.Locator.FilterOptions()
                .setHasText("Primename: „" + title + "“"))).hasCount(1);

        // Pakeitus datą, suplanuojamas naujas priminimas (nauja versija)
        alice.navigate(path);
        alice.getByTestId("as-edit-due").fill(due.plusHours(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        alice.getByTestId("as-edit-save").click();
        assertThat(alice.getByTestId("flash-success")).hasText("Atsiskaitymas atnaujintas.");
        dispatcher.dispatch(clock.instant());
        assertThat(emailsWithSubject(bob, bobUser.email(), title)).hasCount(2);
    }

    @Test
    void disabledReminderIsNotSent() {
        Page page = newPage();
        User user = registerAndLogin(page, "noremind", "Be Priminimų");
        LocalDateTime due = LocalDateTime.now(clock.withZone(VILNIUS)).plusHours(2).withSecond(0).withNano(0);
        String title = "Asmeninis egzaminas " + System.nanoTime();
        String path = createAssessment(page, title, due, null);

        page.navigate(path);
        assertThat(page.getByTestId("reminder-source")).hasText("Taikomi numatytieji nustatymai.");
        page.getByTestId("rem-enabled").uncheck();
        page.getByTestId("rem-save").click();
        assertThat(page.getByTestId("flash-success")).hasText("Priminimo nustatymai išsaugoti.");
        assertThat(page.getByTestId("reminder-source")).hasText("Taikomi individualūs nustatymai.");

        dispatcher.dispatch(clock.instant());
        assertThat(emailsWithSubject(page, user.email(), title)).hasCount(0);
    }

    @Test
    void reminderPreferencesArePersisted() {
        Page page = newPage();
        registerAndLogin(page, "prefs", "Nustatymai");
        page.navigate("/calendar/settings");
        page.getByTestId("pref-minutes").selectOption("60");
        page.getByTestId("pref-email").uncheck();
        page.getByTestId("pref-save").click();
        assertThat(page.getByTestId("flash-success")).hasText("Priminimų nustatymai išsaugoti.");
        assertThat(page.getByTestId("pref-minutes")).hasValue("60");
        assertThat(page.getByTestId("pref-email")).not().isChecked();
        assertThat(page.getByTestId("pref-platform")).isChecked();
    }

    @Test
    void onlyGroupMembersCanCreateGroupAssessments() {
        Page outsider = newPage();
        registerAndLogin(outsider, "nonmember", "Ne Narys");
        outsider.navigate("/groups");
        String groupId = outsider.locator("tr[data-group='" + GROUP + "']").getAttribute("data-group-id");

        outsider.navigate("/calendar");
        outsider.getByTestId("as-title").fill("Netikras grupės atsiskaitymas");
        outsider.getByTestId("as-subject").selectOption(new SelectOption().setLabel(SUBJECT));
        outsider.getByTestId("as-due").fill(LocalDateTime.now(VILNIUS).plusDays(3).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        outsider.getByTestId("as-group").check();
        // Serverio pusės patikra: grupė įterpiama į formą apeinant sąsają
        outsider.getByTestId("as-group-id").evaluate("(el, id) => { const o = new Option('x', id); el.add(o); el.value = id; }", groupId);
        outsider.getByTestId("as-submit").click();
        assertThat(outsider.getByTestId("flash-error")).hasText("Grupės atsiskaitymą gali įvesti tik tos grupės narys.");
    }
}
