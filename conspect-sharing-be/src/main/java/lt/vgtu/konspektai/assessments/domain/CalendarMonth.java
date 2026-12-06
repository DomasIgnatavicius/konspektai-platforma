package lt.vgtu.konspektai.assessments.domain;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import lt.vgtu.konspektai.catalog.domain.CatalogItem;

/**
 * Kalendoriaus mėnuo: savaitės (pirmadienis–sekmadienis) su atsiskaitymais ir formos pasirinkimai.
 */
public record CalendarMonth(YearMonth month, LocalDate today, List<List<LocalDate>> weeks, List<CalendarEntry> entries,
                            List<CatalogItem> groups, List<CatalogItem> subjects) {
}
