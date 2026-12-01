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
import kz.kaznaru.capstone.service.queue.QueueBoard;

/**
 * Facade (4-дәріс): консоль үшін бір кіру нүктесі. Оқу әрекеттерін (дәрігерлер, слоттар, кезек
 * экраны, кесте) сервистерден алады, ал күйді өзгертетін барлық әрекетті Proxy (ClinicActions)
 * арқылы жібереді — бұл Facade + Proxy комбинациясы.
 */
public class ClinicFacade {
    private final BookingService booking;
    private final ScheduleService schedule;
    private final QueueBoard board;
    private final ClinicActions actions;
    private final CurrentUser user;

    public ClinicFacade(BookingService booking, ScheduleService schedule, QueueBoard board,
                        ClinicActions actions, CurrentUser user) {
        this.booking = booking;
        this.schedule = schedule;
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
        return actions.book(new BookingRequest(patientId, slotId, complaint));
    }

    public void cancel(long appointmentId) {
        actions.cancel(appointmentId);
    }

    public Optional<String> undo() {
        return actions.undo();
    }

    public String checkIn(long appointmentId) {
        return actions.checkIn(appointmentId).ticket();
    }

    public Optional<Appointment> callNext(long doctorId) {
        return actions.callNext(doctorId);
    }

    public void complete(long appointmentId) {
        actions.complete(appointmentId);
    }

    public void markNoShow(long appointmentId) {
        actions.markNoShow(appointmentId);
    }

    public int sendReminders() {
        return actions.sendReminders();
    }

    public List<String> queueScreen() {
        return board.render();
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