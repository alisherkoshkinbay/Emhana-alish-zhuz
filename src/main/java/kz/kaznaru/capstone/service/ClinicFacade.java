package kz.kaznaru.capstone.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.domain.Doctor;
import kz.kaznaru.capstone.domain.TimeSlot;
import kz.kaznaru.capstone.service.access.ClinicActions;
import kz.kaznaru.capstone.service.access.CurrentUser;
import kz.kaznaru.capstone.service.access.Role;
import kz.kaznaru.capstone.service.command.BookAppointmentCommand;
import kz.kaznaru.capstone.service.command.CommandHistory;
import kz.kaznaru.capstone.service.queue.QueueBoard;

/**
 * Facade (4-дәріс): консоль үшін бір кіру нүктесі. Ішкі сервистерді (жазылу, кезек, еске салу,
 * кесте, undo тарихы) біріктіреді. Рұқсат қажет әрекеттерді Proxy (ClinicActions) арқылы
 * жібереді — бұл Facade + Proxy комбинациясы.
 */
public class ClinicFacade {
    private final BookingService booking;
    private final QueueService queue;
    private final ReminderService reminders;
    private final ScheduleService schedule;
    private final CommandHistory history;
    private final QueueBoard board;
    private final ClinicActions actions;
    private final CurrentUser user;

    public ClinicFacade(BookingService booking, QueueService queue, ReminderService reminders,
                        ScheduleService schedule, CommandHistory history, QueueBoard board,
                        ClinicActions actions, CurrentUser user) {
        this.booking = booking;
        this.queue = queue;
        this.reminders = reminders;
        this.schedule = schedule;
        this.history = history;
        this.board = board;
        this.actions = actions;
        this.user = user;
    }

    public List<Doctor> doctors() {
        return booking.doctors();
    }

    public List<TimeSlot> freeSlots(long doctorId) {
        return booking.freeSlots(doctorId);
    }

    public Appointment book(long patientId, long slotId, String complaint) {
        BookingRequest request = new BookingRequest(patientId, slotId, complaint);
        return history.run(new BookAppointmentCommand(booking, request)).result();
    }

    public void cancel(long appointmentId) {
        actions.cancel(appointmentId);
    }

    public Optional<String> undo() {
        return history.undoLast();
    }

    public String checkIn(long appointmentId) {
        return queue.checkIn(appointmentId).ticket();
    }

    public Optional<Appointment> callNext(long doctorId) {
        return actions.callNext(doctorId);
    }

    public void complete(long appointmentId) {
        queue.complete(appointmentId);
    }

    public void markNoShow(long appointmentId) {
        queue.markNoShow(appointmentId);
    }

    public List<String> queueScreen() {
        return board.render();
    }

    public int sendReminders() {
        return reminders.sendDueReminders();
    }

    public Set<String> scheduleFormats() {
        return schedule.formats();
    }

    public String doctorSchedule(long doctorId, String format) {
        return schedule.doctorSchedule(doctorId, format);
    }

    public void login(Role role, long id) {
        user.login(role, id);
    }

    public String currentUser() {
        return user.describe();
    }
}