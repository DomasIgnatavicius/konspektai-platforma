package lt.vgtu.konspektai.catalog.domain;

import java.util.UUID;

/** Studijų grupė vartotojo požiūriu: ar jis yra grupės narys. */
public record StudyGroup(UUID id, String name, String programName, boolean member) {
}
