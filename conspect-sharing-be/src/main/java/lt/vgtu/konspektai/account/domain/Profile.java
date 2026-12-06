package lt.vgtu.konspektai.account.domain;

import java.util.List;
import java.util.UUID;

import lt.vgtu.konspektai.catalog.domain.CatalogItem;

/** Vartotojo profilis su studijų programa, grupėmis ir galimomis laiko juostomis. */
public record Profile(String email, String displayName, String timezone, UUID programId, String programName,
                      String role, List<String> timezones, List<CatalogItem> groups) {
}
