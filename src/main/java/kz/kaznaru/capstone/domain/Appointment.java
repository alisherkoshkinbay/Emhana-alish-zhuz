package kz.kaznaru.capstone.domain;

import java.time.LocalDateTime;
import java.util.Objects;

import kz.kaznaru.capstone.domain.state.AppointmentState;
import kz.kaznaru.capstone.domain.state.BookedState;

/** Пациенттің нақты слотқа жазылуы. Күйге байланысты ережелерді State объектісі шешеді. */
public final class Appointment {
    private final long id;
    private final long patientId;
    private final long doctorId;
    private final long slotId;
    private final LocalDateTime start;
    private final String complaint;
    private AppointmentState state = new BookedState();
    private String ticket;
    private LocalDateTime checkedInAt;
    private boolean reminderSent;

    public Appointment(long id, long patientId, long doctorId, long slotId,
                       LocalDateTime start, String complaint) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.slotId = slotId;
        this.start = Objects.requireNonNull(start, "start");
        this.complaint = complaint == null ? "" : complaint;
    }

        /** Сақталған жазбадан объектіні қайта құрастыру (тек Repository қолданады). */
    public static Appointment restore(long id, long patientId, long doctorId, long slotId, LocalDateTime start,
                                      String complaint, AppointmentStatus status, String ticket,
                                      LocalDateTime checkedInAt, boolean reminderSent) {
        Appointment a = new Appointment(id, patientId, doctorId, slotId, start, complaint);
        a.state = AppointmentState.of(Objects.requireNonNull(status));
        a.ticket = ticket;
        a.checkedInAt = checkedInAt;
        a.reminderSent = reminderSent;
        return a;
    }
    public void cancel() {
        state = state.cancel();
    }

    public void checkIn(String newTicket, LocalDateTime at) {
        state = state.checkIn();
        ticket = newTicket;
        checkedInAt = at;
    }

    public void call() {
        state = state.call();
    }

    public void complete() {
        state = state.complete();
    }

    public void markNoShow() {
        state = state.markNoShow();
    }

    /** Undo үшін: бұрынғы күйді қайтарады (тек Command қолданады). */
    public void restoreStatus(AppointmentStatus previous) {
        this.state = AppointmentState.of(Objects.requireNonNull(previous));
    }

    /** Слотты алып тұратын күй ме (бос емес). */
    public boolean isActive() {
        return state.isActive();
    }

    public void markReminderSent() {
        this.reminderSent = true;
    }

    public long id() {
        return id;
    }

    public long patientId() {
        return patientId;
    }

    public long doctorId() {
        return doctorId;
    }

    public long slotId() {
        return slotId;
    }

    public LocalDateTime start() {
        return start;
    }

    public String complaint() {
        return complaint;
    }

    public AppointmentStatus status() {
        return state.status();
    }

    public String ticket() {
        return ticket;
    }

    public LocalDateTime checkedInAt() {
        return checkedInAt;
    }

    public boolean reminderSent() {
        return reminderSent;
    }
}