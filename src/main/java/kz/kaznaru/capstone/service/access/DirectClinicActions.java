package kz.kaznaru.capstone.service.access;

import java.util.Optional;

import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.service.BookingRequest;
import kz.kaznaru.capstone.service.BookingService;
import kz.kaznaru.capstone.service.QueueService;
import kz.kaznaru.capstone.service.ReminderService;
import kz.kaznaru.capstone.service.command.BookAppointmentCommand;
import kz.kaznaru.capstone.service.command.CancelAppointmentCommand;
import kz.kaznaru.capstone.service.command.CommandHistory;

/** Нақты орындаушы (Real Subject): рұқсатты тексермейді, тек жұмысты істейді. */
public class DirectClinicActions implements ClinicActions {
    private final BookingService booking;
    private final QueueService queue;
    private final ReminderService reminders;
    private final CommandHistory history;

    public DirectClinicActions(BookingService booking, QueueService queue, ReminderService reminders,
                               CommandHistory history) {
        this.booking = booking;
        this.queue = queue;
        this.reminders = reminders;
        this.history = history;
    }

    @Override
    public Appointment book(BookingRequest request) {
        return history.run(new BookAppointmentCommand(booking, request)).result();
    }

    @Override
    public void cancel(long appointmentId) {
        history.run(new CancelAppointmentCommand(booking, appointmentId));
    }

    @Override
    public Optional<String> undo() {
        return history.undoLast();
    }

    @Override
    public Appointment checkIn(long appointmentId) {
        return queue.checkIn(appointmentId);
    }

    @Override
    public Optional<Appointment> callNext(long doctorId) {
        return queue.callNext(doctorId);
    }

    @Override
    public void complete(long appointmentId) {
        queue.complete(appointmentId);
    }

    @Override
    public void markNoShow(long appointmentId) {
        queue.markNoShow(appointmentId);
    }

    @Override
    public int sendReminders() {
        return reminders.sendDueReminders();
    }
}