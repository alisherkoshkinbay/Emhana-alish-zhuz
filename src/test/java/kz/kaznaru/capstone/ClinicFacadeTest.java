package kz.kaznaru.capstone;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.domain.AppointmentStatus;
import kz.kaznaru.capstone.domain.ClinicException;
import kz.kaznaru.capstone.service.ClinicFacade;
import kz.kaznaru.capstone.service.ReminderService;
import kz.kaznaru.capstone.service.ScheduleService;
import kz.kaznaru.capstone.service.access.AccessProxy;
import kz.kaznaru.capstone.service.access.CurrentUser;
import kz.kaznaru.capstone.service.access.DirectClinicActions;
import kz.kaznaru.capstone.service.access.Role;
import kz.kaznaru.capstone.service.command.CommandHistory;
import kz.kaznaru.capstone.service.queue.QueueBoard;
import kz.kaznaru.capstone.service.report.TextScheduleReport;

/** Facade + Proxy комбинациясы: UI тек фасадты біледі, ал фасад рұқсатты Proxy арқылы тексертеді. */
class ClinicFacadeTest {
    private final Fixture f = new Fixture();
    private final CommandHistory history = new CommandHistory();
    private final CurrentUser user = new CurrentUser();
    private final QueueBoard board = new QueueBoard();
    private final ClinicFacade clinic;

    ClinicFacadeTest() {
        f.events.subscribe(board);
        ReminderService reminders =
            new ReminderService(f.appointments, f.patients, f.doctors, f.channels, f.clock, Duration.ofHours(24));
        clinic = new ClinicFacade(f.booking,
            new ScheduleService(f.doctors, f.patients, f.slots, f.appointments, List.of(new TextScheduleReport())),
            board, new AccessProxy(new DirectClinicActions(f.booking, f.queue, reminders, history), f.booking, user),
            user);
    }

    @Test
    void fullVisitThroughOneEntryPoint() {
        Appointment a = clinic.book(1, clinic.freeSlots(1).get(0).id(), "бас ауруы");
        assertEquals("A-001", clinic.checkIn(a.id()));
        assertEquals(a.id(), clinic.callNext(1).orElseThrow().id());
        assertTrue(String.join("\n", clinic.queueScreen()).contains("A-001"));
        clinic.complete(a.id());
        assertEquals(AppointmentStatus.COMPLETED, a.status());
        assertEquals(3, clinic.doctors().size());
    }

    @Test
    void facadeSendsProtectedActionsThroughProxy() {
        Appointment other = clinic.book(2, clinic.freeSlots(1).get(0).id(), "");
        clinic.login(Role.PATIENT, 1);
        assertEquals("Пациент #1", clinic.currentUser());
        assertThrows(ClinicException.class, () -> clinic.cancel(other.id()));
        assertEquals(AppointmentStatus.BOOKED, other.status());
        clinic.login(Role.RECEPTIONIST, 0);
        clinic.cancel(other.id());
        assertEquals("Бас тарту #" + other.id(), clinic.undo().orElseThrow());
        assertEquals(AppointmentStatus.BOOKED, other.status());
    }
}