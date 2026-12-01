package kz.kaznaru.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.domain.AppointmentRepository;
import kz.kaznaru.capstone.domain.AppointmentStatus;
import kz.kaznaru.capstone.infra.FileAppointmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Файл режимі ортақ контракттан өтеді және деректерді қайта іске қосқаннан кейін сақтайды. */
class FileAppointmentRepositoryTest extends AppointmentRepositoryContract {
    @TempDir
    Path dir;

    @Override
    protected AppointmentRepository newRepository() {
        return new FileAppointmentRepository(dir.resolve("appointments.tsv"));
    }

    @Test
    void dataSurvivesRestart() {
        Appointment a = new Appointment(repo.nextId(), 1, 2, 3, NINE, "қызу\tбар");
        a.checkIn("A-007", NINE.minusMinutes(5));
        a.markReminderSent();
        repo.save(a);

        AppointmentRepository reopened = newRepository();
        Appointment loaded = reopened.findById(a.id()).orElseThrow();
        assertEquals(AppointmentStatus.WAITING, loaded.status());
        assertEquals("A-007", loaded.ticket());
        assertEquals(NINE.minusMinutes(5), loaded.checkedInAt());
        assertTrue(loaded.reminderSent());
        assertEquals("қызу бар", loaded.complaint());
        assertEquals(a.id() + 1, reopened.nextId(), "жаңа id бұрынғылармен қайталанбауы керек");
    }

    @Test
    void missingFileMeansEmptyRepository() {
        assertTrue(new FileAppointmentRepository(dir.resolve("missing/none.tsv")).findAll().isEmpty());
    }
}
