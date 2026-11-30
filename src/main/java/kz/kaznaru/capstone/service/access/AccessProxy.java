package kz.kaznaru.capstone.service.access;

import java.util.Optional;

import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.domain.ClinicException;
import kz.kaznaru.capstone.service.BookingService;

/**
 * Proxy (қорғаушы): нақты орындаушымен бірдей интерфейсі бар, бірақ алдымен рұқсатты
 * тексереді (US-09). Рұқсат болса ғана әрекетті нақты орындаушыға береді.
 */
public class AccessProxy implements ClinicActions {
    private final ClinicActions target;
    private final BookingService booking;
    private final CurrentUser user;

    public AccessProxy(ClinicActions target, BookingService booking, CurrentUser user) {
        this.target = target;
        this.booking = booking;
        this.user = user;
    }

    @Override
    public void cancel(long appointmentId) {
        Appointment a = booking.get(appointmentId);
        boolean allowed = switch (user.role()) {
            case RECEPTIONIST -> true;
            case PATIENT -> a.patientId() == user.id();
            case DOCTOR -> false;
        };
        check(allowed);
        target.cancel(appointmentId);
    }

    @Override
    public Optional<Appointment> callNext(long doctorId) {
        boolean allowed = switch (user.role()) {
            case RECEPTIONIST -> true;
            case DOCTOR -> doctorId == user.id();
            case PATIENT -> false;
        };
        check(allowed);
        return target.callNext(doctorId);
    }

    private void check(boolean allowed) {
        if (!allowed) {
            throw new ClinicException("Қолжетімділік жоқ: " + user.describe());
        }
    }
}