package kz.kaznaru.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.domain.AppointmentStatus;
import kz.kaznaru.capstone.domain.ClinicException;
import kz.kaznaru.capstone.service.BookingRequest;
import kz.kaznaru.capstone.service.ReminderService;
import kz.kaznaru.capstone.service.access.AccessProxy;
import kz.kaznaru.capstone.service.access.ClinicActions;
import kz.kaznaru.capstone.service.access.CurrentUser;
import kz.kaznaru.capstone.service.access.DirectClinicActions;
import kz.kaznaru.capstone.service.access.Role;
import kz.kaznaru.capstone.service.command.CommandHistory;
import org.junit.jupiter.api.Test;

/** Proxy: US-09 — әр рөл тек өзіне рұқсат етілген әрекетті жасайды. */
class AccessProxyTest {
    private final Fixture f = new Fixture();
    private final CurrentUser user = new CurrentUser();
    private final ClinicActions actions = new AccessProxy(new DirectClinicActions(f.booking, f.queue,
        new ReminderService(f.appointments, f.patients, f.doctors, f.channels, f.clock, Duration.ofHours(24)),
        new CommandHistory()), f.booking, user);

    private BookingRequest request(long patientId) {
        return new BookingRequest(patientId, f.freeSlot(1, 0).id(), "");
    }

    @Test
    void patientBooksAndCancelsOnlyForSelf() {
        user.login(Role.PATIENT, 1);
        assertThrows(ClinicException.class, () -> actions.book(request(2)));
        Appointment own = actions.book(request(1));
        actions.cancel(own.id());
        assertEquals(AppointmentStatus.CANCELLED, own.status());
    }

    @Test
    void patientCannotCancelSomeoneElsesBooking() {
        Appointment other = f.book(2, 1, 0);
        user.login(Role.PATIENT, 1);
        assertThrows(ClinicException.class, () -> actions.cancel(other.id()));
        assertEquals(AppointmentStatus.BOOKED, other.status(), "бөтен жазылу өзгермеуі керек");
    }

    @Test
    void onlyReceptionistChecksInUndoesAndSendsReminders() {
        Appointment a = f.book(1, 1, 0);
        for (Role role : new Role[] {Role.PATIENT, Role.DOCTOR}) {
            user.login(role, 1);
            assertThrows(ClinicException.class, () -> actions.checkIn(a.id()));
            assertThrows(ClinicException.class, actions::undo);
            assertThrows(ClinicException.class, actions::sendReminders);
        }
        user.login(Role.RECEPTIONIST, 0);
        assertEquals("A-001", actions.checkIn(a.id()).ticket());
    }

    @Test
    void doctorWorksOnlyWithOwnQueueAndPatients() {
        Appointment a = f.book(1, 1, 0);
        f.queue.checkIn(a.id());
        user.login(Role.DOCTOR, 2);
        assertThrows(ClinicException.class, () -> actions.callNext(1));
        assertThrows(ClinicException.class, () -> actions.markNoShow(a.id()));
        user.login(Role.DOCTOR, 1);
        assertEquals(a.id(), actions.callNext(1).orElseThrow().id());
        user.login(Role.DOCTOR, 2);
        assertThrows(ClinicException.class, () -> actions.complete(a.id()));
        user.login(Role.DOCTOR, 1);
        actions.complete(a.id());
        assertEquals(AppointmentStatus.COMPLETED, a.status());
    }

    @Test
    void doctorCannotCancelAndPatientCannotCall() {
        Appointment a = f.book(1, 1, 0);
        user.login(Role.DOCTOR, 1);
        assertThrows(ClinicException.class, () -> actions.cancel(a.id()));
        user.login(Role.PATIENT, 1);
        assertThrows(ClinicException.class, () -> actions.callNext(1));
        assertThrows(ClinicException.class, () -> actions.complete(a.id()));
    }

    @Test
    void receptionistCanDoEverything() {
        Appointment a = actions.book(request(1));
        actions.cancel(a.id());
        assertEquals(AppointmentStatus.CANCELLED, a.status());
        assertEquals("Бас тарту #" + a.id(), actions.undo().orElseThrow());
        assertEquals(1, actions.sendReminders(), "қайтарылған жазылуға еске салғыш кетеді");
        assertEquals("Тіркеуші", user.describe());
    }
}