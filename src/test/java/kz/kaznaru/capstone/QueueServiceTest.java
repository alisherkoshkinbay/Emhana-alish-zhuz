package kz.kaznaru.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.domain.ClinicException;

class QueueServiceTest {
    private final Fixture f = new Fixture();

    @Test
    void ticketsAreSequential() {
        assertEquals("A-001", f.queue.checkIn(f.book(1, 1, 0).id()).ticket());
        assertEquals("A-002", f.queue.checkIn(f.book(2, 2, 0).id()).ticket());
    }

    @Test
    void emptyQueueReturnsNothing() {
        assertTrue(f.queue.callNext(1).isEmpty());
    }

    @Test
    void doctorMustFinishCurrentPatientFirst() {
        Appointment a = f.book(1, 1, 0);
        Appointment b = f.book(2, 1, 1);
        f.queue.checkIn(a.id());
        f.queue.checkIn(b.id());
        f.queue.callNext(1);
        assertThrows(ClinicException.class, () -> f.queue.callNext(1));
        f.queue.complete(a.id());
        assertEquals(b.id(), f.queue.callNext(1).orElseThrow().id());
    }

    @Test
    void cannotCheckInTwice() {
        Appointment a = f.book(1, 1, 0);
        f.queue.checkIn(a.id());
        assertThrows(IllegalStateException.class, () -> f.queue.checkIn(a.id()));
        assertThrows(ClinicException.class, () -> f.queue.checkIn(404));
    }

    @Test
    void checkInOnlyOnAppointmentDay() {
        Appointment tomorrow = f.book(1, 1, 6);
        assertThrows(ClinicException.class, () -> f.queue.checkIn(tomorrow.id()));
    }

    @Test
    void checkInRejectedWhenMoreThan15MinutesLate() {
        Appointment late = new Appointment(100, 1, 1, 1, Fixture.NOW.minusMinutes(30), "");
        f.appointments.save(late);
        assertThrows(ClinicException.class, () -> f.queue.checkIn(late.id()));
        Appointment slightlyLate = new Appointment(101, 2, 1, 2, Fixture.NOW.minusMinutes(10), "");
        f.appointments.save(slightlyLate);
        assertEquals("A-001", f.queue.checkIn(slightlyLate.id()).ticket());
    }
}
