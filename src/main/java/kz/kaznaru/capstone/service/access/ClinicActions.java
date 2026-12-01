package kz.kaznaru.capstone.service.access;

import java.util.Optional;

import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.service.BookingRequest;

/**
 * Жүйенің күйін өзгертетін (қорғалатын) барлық әрекет. Proxy де, нақты орындаушы да осы
 * интерфейсті іске асырады, сондықтан UI олардың қайсысымен сөйлесіп тұрғанын білмейді.
 */
public interface ClinicActions {
    Appointment book(BookingRequest request);

    void cancel(long appointmentId);

    Optional<String> undo();

    Appointment checkIn(long appointmentId);

    Optional<Appointment> callNext(long doctorId);

    void complete(long appointmentId);

    void markNoShow(long appointmentId);

    int sendReminders();
}