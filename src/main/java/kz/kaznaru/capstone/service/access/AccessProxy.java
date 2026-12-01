package kz.kaznaru.capstone.service.access;

import java.util.Optional;

import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.domain.ClinicException;
import kz.kaznaru.capstone.service.BookingRequest;
import kz.kaznaru.capstone.service.BookingService;

/**
 * Proxy (қорғаушы): нақты орындаушымен бірдей интерфейсі бар, бірақ әр қорғалатын әрекеттің
 * алдында рөлді тексереді (US-09). Рұқсат болса ғана әрекетті нақты орындаушыға береді.
 *
 * <p>Ережелер: тіркеуші — бәрін; пациент — тек өзін жазады және өз жазылуынан бас тартады;
 * дәрігер — тек өз кезегін шақырады, өз пациентін аяқтайды және «келмеді» деп белгілейді.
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
    public Appointment book(BookingRequest request) {
        check(isReceptionist() || isPatient(request.patientId()));
        return target.book(request);
    }

    @Override
    public void cancel(long appointmentId) {
        check(isReceptionist() || isPatient(booking.get(appointmentId).patientId()));
        target.cancel(appointmentId);
    }

    @Override
    public Optional<String> undo() {
        check(isReceptionist());
        return target.undo();
    }

    @Override
    public Appointment checkIn(long appointmentId) {
        check(isReceptionist());
        return target.checkIn(appointmentId);
    }

    @Override
    public Optional<Appointment> callNext(long doctorId) {
        check(isReceptionist() || isDoctor(doctorId));
        return target.callNext(doctorId);
    }

    @Override
    public void complete(long appointmentId) {
        check(isReceptionist() || isDoctor(booking.get(appointmentId).doctorId()));
        target.complete(appointmentId);
    }

    @Override
    public void markNoShow(long appointmentId) {
        check(isReceptionist() || isDoctor(booking.get(appointmentId).doctorId()));
        target.markNoShow(appointmentId);
    }

    @Override
    public int sendReminders() {
        check(isReceptionist());
        return target.sendReminders();
    }

    private boolean isReceptionist() {
        return user.role() == Role.RECEPTIONIST;
    }

    private boolean isPatient(long patientId) {
        return user.role() == Role.PATIENT && user.id() == patientId;
    }

    private boolean isDoctor(long doctorId) {
        return user.role() == Role.DOCTOR && user.id() == doctorId;
    }

    private void check(boolean allowed) {
        if (!allowed) {
            throw new ClinicException("Қолжетімділік жоқ: " + user.describe());
        }
    }
}