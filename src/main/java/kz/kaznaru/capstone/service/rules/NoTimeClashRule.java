package kz.kaznaru.capstone.service.rules;

import kz.kaznaru.capstone.domain.AppointmentRepository;
import kz.kaznaru.capstone.domain.ClinicException;
import kz.kaznaru.capstone.domain.Patient;
import kz.kaznaru.capstone.domain.TimeSlot;

/** Пациент бір уақытта екі жерде бола алмайды. */
public class NoTimeClashRule extends BookingRule {
    private final AppointmentRepository appointments;

    public NoTimeClashRule(AppointmentRepository appointments) {
        this.appointments = appointments;
    }

    @Override
    protected void verify(Patient patient, TimeSlot slot) {
        boolean clash = appointments.findByPatient(patient.id()).stream()
            .anyMatch(a -> a.isActive() && a.start().equals(slot.start()));
        if (clash) {
            throw new ClinicException("Пациенттің осы уақытта басқа жазылуы бар");
        }
    }
}
