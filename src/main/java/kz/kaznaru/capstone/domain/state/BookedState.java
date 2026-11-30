package kz.kaznaru.capstone.domain.state;

import kz.kaznaru.capstone.domain.AppointmentStatus;

/** Жазылды: пациент әлі келген жоқ. */
public class BookedState extends AppointmentState {
    @Override
    public AppointmentStatus status() {
        return AppointmentStatus.BOOKED;
    }

    @Override
    public AppointmentState cancel() {
        return new FinishedState(AppointmentStatus.CANCELLED);
    }

    @Override
    public AppointmentState checkIn() {
        return new WaitingState();
    }

    @Override
    public AppointmentState markNoShow() {
        return new FinishedState(AppointmentStatus.NO_SHOW);
    }

    @Override
    public boolean isActive() {
        return true;
    }
}