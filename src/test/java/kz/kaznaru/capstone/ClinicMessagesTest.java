package kz.kaznaru.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import kz.kaznaru.capstone.service.notify.ClinicMessages;
import org.junit.jupiter.api.Test;

/** Барлық хабарлама бір жерде, бір тілде, бір форматта. */
class ClinicMessagesTest {
    private final Fixture f = new Fixture();
    private final ClinicMessages messages = new ClinicMessages(f.doctors);
    private final LocalDateTime nine = LocalDateTime.of(2026, 11, 18, 9, 0);

    @Test
    void sameDoctorLabelAndTimeFormatEverywhere() {
        assertEquals("Сіз 18.11 09:00 Др. Асқар Ахметов (101-кабинет) қабылдауына жазылдыңыз.",
            messages.booked(nine, 1));
        assertEquals("Еске салу: 18.11 09:00 Др. Асқар Ахметов (101-кабинет) қабылдауы.",
            messages.reminder(nine, 1));
        assertEquals("18.11 09:00 Др. Асқар Ахметов (101-кабинет) қабылдауына жазылу жойылды.",
            messages.cancelled(nine, 1));
        assertEquals("18.11 09:00 Др. Асқар Ахметов (101-кабинет) қабылдауына жазылу қалпына келтірілді.",
            messages.restored(nine, 1));
        assertEquals("Талон A-001: 101-кабинетке кіріңіз.", messages.called("A-001", "101"));
    }

    @Test
    void unknownDoctorFallsBackToWord() {
        assertEquals("Еске салу: 18.11 09:00 дәрігер қабылдауы.", messages.reminder(nine, 99));
    }
}
