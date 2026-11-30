package kz.kaznaru.capstone.service.notify;

import kz.kaznaru.capstone.domain.DoctorRepository;
import kz.kaznaru.capstone.domain.PatientRepository;
import kz.kaznaru.capstone.service.event.ClinicEvent;
import kz.kaznaru.capstone.service.event.ClinicEventListener;

/** Observer: жазылу оқиғаларын пациенттің таңдаған арнасы арқылы хабарлама етіп жібереді. */
public class PatientNotifier implements ClinicEventListener {
    private final PatientRepository patients;
    private final ReminderChannelFactory channels;
    private final ClinicMessages messages;

    public PatientNotifier(PatientRepository patients, DoctorRepository doctors, ReminderChannelFactory channels) {
        this.patients = patients;
        this.channels = channels;
        this.messages = new ClinicMessages(doctors);
    }

    @Override
    public void onEvent(ClinicEvent e) {
        String text = switch (e.type()) {
            case BOOKED -> messages.booked(e.slotStart(), e.doctorId());
            case CANCELLED -> messages.cancelled(e.slotStart(), e.doctorId());
            case RESTORED -> messages.restored(e.slotStart(), e.doctorId());
            case CALLED -> messages.called(e.ticket(), e.room());
            default -> null;
        };
        if (text == null) {
            return;
        }
        patients.findById(e.patientId())
            .ifPresent(p -> channels.create(p.preferredChannel()).send(p, text));
    }
}
