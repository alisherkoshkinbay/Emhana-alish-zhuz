package kz.kaznaru.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.domain.AppointmentRepository;
import kz.kaznaru.capstone.domain.AppointmentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Ортақ контракт: AppointmentRepository-дің кез келген іске асыруы (жад, файл) осы тесттерден
 * өтуі керек. Әр іске асыру үшін тек newRepository() жазылады.
 */
abstract class AppointmentRepositoryContract {
    protected static final LocalDateTime NINE = LocalDateTime.of(2026, 11, 18, 9, 0);
    protected AppointmentRepository repo;

    protected abstract AppointmentRepository newRepository();

    @BeforeEach
    void setUp() {
        repo = newRepository();
    }

    protected Appointment appointment(long patientId, long doctorId) {
        return new Appointment(repo.nextId(), patientId, doctorId, 1, NINE, "бас ауруы");
    }

    @Test
    void savedAppointmentIsFoundById() {
        Appointment a = appointment(1, 1);
        repo.save(a);
        Appointment found = repo.findById(a.id()).orElseThrow();
        assertEquals(a.patientId(), found.patientId());
        assertEquals(NINE, found.start());
        assertEquals("бас ауруы", found.complaint());
    }

    @Test
    void idsAreUnique() {
        assertNotEquals(repo.nextId(), repo.nextId());
    }

    @Test
    void filtersByDoctorAndPatient() {
        repo.save(appointment(1, 1));
        repo.save(appointment(2, 1));
        repo.save(appointment(1, 2));
        assertEquals(2, repo.findByDoctor(1).size());
        assertEquals(2, repo.findByPatient(1).size());
        assertEquals(3, repo.findAll().size());
    }

    @Test
    void stateChangeIsKeptAfterSave() {
        Appointment a = appointment(1, 1);
        repo.save(a);
        a.checkIn("A-001", NINE.minusMinutes(5));
        repo.save(a);
        Appointment found = repo.findById(a.id()).orElseThrow();
        assertEquals(AppointmentStatus.WAITING, found.status());
        assertEquals("A-001", found.ticket());
    }

    @Test
    void deleteRemovesAppointment() {
        Appointment a = appointment(1, 1);
        repo.save(a);
        repo.delete(a.id());
        assertTrue(repo.findById(a.id()).isEmpty());
        assertEquals(List.of(), repo.findAll());
    }
}
