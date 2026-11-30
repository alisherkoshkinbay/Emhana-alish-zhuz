package kz.kaznaru.capstone.domain;

/**
 * Пациент. {@code preferredChannel} — хабарлама арнасының коды ("SMS", "EMAIL", ...);
 * нақты арнаны service қабатындағы фабрика таңдайды.
 */
public record Patient(long id, String fullName, String phone, String email, String preferredChannel) {
    public Patient {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Пациенттің аты бос болмауы керек");
        }
        if (preferredChannel == null || preferredChannel.isBlank()) {
            throw new IllegalArgumentException("Хабарлама арнасы көрсетілуі керек");
        }
    }
}
