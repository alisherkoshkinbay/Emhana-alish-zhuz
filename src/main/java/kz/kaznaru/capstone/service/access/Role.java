package kz.kaznaru.capstone.service.access;

/** Жүйеге кірген адамның рөлі. */
public enum Role {
    RECEPTIONIST("Тіркеуші"),
    PATIENT("Пациент"),
    DOCTOR("Дәрігер");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}