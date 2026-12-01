package kz.kaznaru.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.LocalDateTime;
import kz.kaznaru.capstone.domain.SlotRepository;
import kz.kaznaru.capstone.domain.TimeSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Ортақ контракт: SlotRepository-дің кез келген іске асыруы осы тесттерден өтуі керек. */
abstract class SlotRepositoryContract {
    protected static final LocalDateTime NINE = LocalDateTime.of(2026, 11, 18, 9, 0);
    protected SlotRepository repo;

    protected abstract SlotRepository newRepository();

    @BeforeEach
    void setUp() {
        repo = newRepository();
    }

    protected TimeSlot slot(long doctorId, LocalDateTime start) {
        return new TimeSlot(repo.nextId(), doctorId, start, Duration.ofMinutes(20));
    }

    @Test
    void slotsOfDoctorAreSortedByTime() {
        repo.save(slot(1, NINE.plusHours(1)));
        repo.save(slot(1, NINE));
        repo.save(slot(2, NINE));
        assertEquals(2, repo.findByDoctor(1).size());
        assertEquals(NINE, repo.findByDoctor(1).get(0).start());
    }

    @Test
    void occupiedSlotStaysOccupiedAfterSave() {
        TimeSlot s = slot(1, NINE);
        repo.save(s);
        s.occupy(42);
        repo.save(s);
        TimeSlot found = repo.findById(s.id()).orElseThrow();
        assertFalse(found.isFree());
        assertEquals(Long.valueOf(42), found.appointmentId().orElseThrow());
        assertEquals(NINE.plusMinutes(20), found.end());
    }

    @Test
    void unknownSlotIsEmpty() {
        assertTrue(repo.findById(999).isEmpty());
    }
}
