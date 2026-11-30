package kz.kaznaru.capstone.domain.state;

import kz.kaznaru.capstone.domain.AppointmentStatus;

/** Кезекте: пациент келді, талон алды, шақыруды күтіп отыр. */
public class WaitingState extends AppointmentState {
    @Override
    public AppointmentStatus status() {
        return AppointmentStatus.WAITING;
    }

    @Override
    public AppointmentState cancel() {
        return new FinishedState(AppointmentStatus.CANCELLED);
    }

    @Override
    public AppointmentState call() {
        return new InProgressState();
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