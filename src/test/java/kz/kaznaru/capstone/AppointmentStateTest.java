package kz.kaznaru.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import kz.kaznaru.capstone.domain.AppointmentStatus;
import kz.kaznaru.capstone.domain.state.AppointmentState;
import kz.kaznaru.capstone.domain.state.BookedState;

/** State: әр күй тек өзіне рұқсат етілген әрекетті орындайды. */
class AppointmentStateTest {

    @Test
    void happyPathBookedToCompleted() {
        AppointmentState s = new BookedState();
        s = s.checkIn();
        assertEquals(AppointmentStatus.WAITING, s.status());
        s = s.call();
        assertEquals(AppointmentStatus.IN_PROGRESS, s.status());
        s = s.complete();
        assertEquals(AppointmentStatus.COMPLETED, s.status());
        assertFalse(s.isActive());
    }

    @Test
    void patientInCabinetCannotBeCancelledOrMarkedNoShow() {
        AppointmentState inProgress = new BookedState().checkIn().call();
        assertTrue(inProgress.isActive());
        IllegalStateException e = assertThrows(IllegalStateException.class, inProgress::markNoShow);
        assertEquals("«Қабылдауда» күйінде «Келмеді» деп белгілеу мүмкін емес", e.getMessage());
        assertThrows(IllegalStateException.class, inProgress::cancel);
    }

    @Test
    void finishedStatesAllowNothing() {
        for (AppointmentStatus st : new AppointmentStatus[] {
            AppointmentStatus.COMPLETED, AppointmentStatus.CANCELLED, AppointmentStatus.NO_SHOW}) {
            AppointmentState s = AppointmentState.of(st);
            assertEquals(st, s.status());
            assertFalse(s.isActive());
            assertThrows(IllegalStateException.class, s::cancel);
            assertThrows(IllegalStateException.class, s::checkIn);
            assertThrows(IllegalStateException.class, s::call);
            assertThrows(IllegalStateException.class, s::complete);
            assertThrows(IllegalStateException.class, s::markNoShow);
        }
    }

    @Test
    void restoreFromStatusForUndo() {
        for (AppointmentStatus st : AppointmentStatus.values()) {
            assertEquals(st, AppointmentState.of(st).status());
        }
    }
}