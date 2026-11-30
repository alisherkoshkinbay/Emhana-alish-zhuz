package kz.kaznaru.capstone.service.access;

import java.util.Optional;

import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.service.BookingService;
import kz.kaznaru.capstone.service.QueueService;
import kz.kaznaru.capstone.service.command.CancelAppointmentCommand;
import kz.kaznaru.capstone.service.command.CommandHistory;

/** Нақты орындаушы (Real Subject): рұқсатты тексермейді, тек жұмысты істейді. */
public class DirectClinicActions implements ClinicActions {
    private final BookingService booking;
    private final QueueService queue;
    private final CommandHistory history;

    public DirectClinicActions(BookingService booking, QueueService queue, CommandHistory history) {
        this.booking = booking;
        this.queue = queue;
        this.history = history;
    }

    @Override
    public void cancel(long appointmentId) {
        history.run(new CancelAppointmentCommand(booking, appointmentId));
    }

    @Override
    public Optional<Appointment> callNext(long doctorId) {
        return queue.callNext(doctorId);
    }
}