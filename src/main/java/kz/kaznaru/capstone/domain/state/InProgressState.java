package kz.kaznaru.capstone.domain.state;

import kz.kaznaru.capstone.domain.AppointmentStatus;

/** Қабылдауда: пациент кабинетте. Тек аяқтауға болады. */
public class InProgressState extends AppointmentState {
    @Override
    public AppointmentStatus status() {
        return AppointmentStatus.IN_PROGRESS;
    }

    @Override
    public AppointmentState complete() {
        return new FinishedState(AppointmentStatus.COMPLETED);
    }

    @Override
    public boolean isActive() {
        return true;
    }
}