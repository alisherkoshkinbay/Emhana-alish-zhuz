package kz.kaznaru.capstone.service.access;

import java.util.Optional;

import kz.kaznaru.capstone.domain.Appointment;

/** Рұқсатты қажет ететін әрекеттер. Proxy де, нақты орындаушы да осы интерфейсті іске асырады. */
public interface ClinicActions {
    void cancel(long appointmentId);

    Optional<Appointment> callNext(long doctorId);
}