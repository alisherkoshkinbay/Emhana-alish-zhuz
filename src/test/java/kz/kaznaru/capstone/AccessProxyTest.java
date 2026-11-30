package kz.kaznaru.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.domain.AppointmentStatus;
import kz.kaznaru.capstone.domain.ClinicException;
import kz.kaznaru.capstone.service.access.AccessProxy;
import kz.kaznaru.capstone.service.access.ClinicActions;
import kz.kaznaru.capstone.service.access.CurrentUser;
import kz.kaznaru.capstone.service.access.DirectClinicActions;
import kz.kaznaru.capstone.service.access.Role;
import kz.kaznaru.capstone.service.command.CommandHistory;

/** Proxy: US-09 — әр рөл тек өз әрекетін жасайды. */
class AccessProxyTest {
    private final Fixture f = new Fixture();
    private final CurrentUser user = new CurrentUser();
    private final ClinicActions actions =
        new AccessProxy(new DirectClinicActions(f.booking, f.queue, new CommandHistory()), f.booking, user);

    @Test
    void patientCannotCancelSomeoneElsesBooking() {
        Appointment other = f.book(2, 1, 0);
        user.login(Role.PATIENT, 1);
        assertThrows(ClinicException.class, () -> actions.cancel(other.id()));
        assertEquals(AppointmentStatus.BOOKED, other.status(), "бөтен жазылу өзгермеуі керек");
    }

    @Test
    void patientCanCancelOwnBooking() {
        Appointment own = f.book(1, 1, 0);
        user.login(Role.PATIENT, 1);
        actions.cancel(own.id());
        assertEquals(AppointmentStatus.CANCELLED, own.status());
    }

    @Test
    void doctorCanCallOnlyOwnQueue() {
        Appointment a = f.book(1, 1, 0);
        f.queue.checkIn(a.id());
        user.login(Role.DOCTOR, 2);
        assertThrows(ClinicException.class, () -> actions.callNext(1));
        user.login(Role.DOCTOR, 1);
        assertEquals(a.id(), actions.callNext(1).orElseThrow().id());
    }

    @Test
    void doctorCannotCancelAndPatientCannotCall() {
        Appointment a = f.book(1, 1, 0);
        user.login(Role.DOCTOR, 1);
        assertThrows(ClinicException.class, () -> actions.cancel(a.id()));
        user.login(Role.PATIENT, 1);
        assertThrows(ClinicException.class, () -> actions.callNext(1));
    }

    @Test
    void receptionistCanDoEverything() {
        Appointment a = f.book(1, 1, 0);
        actions.cancel(a.id());
        assertEquals(AppointmentStatus.CANCELLED, a.status());
        assertEquals("Тіркеуші", user.describe());
    }
}