package kz.kaznaru.capstone.domain.state;

import kz.kaznaru.capstone.domain.AppointmentStatus;

/** Соңғы күйлер (Аяқталды, Бас тартылды, Келмеді): бұдан әрі ешқандай әрекет жоқ. */
public class FinishedState extends AppointmentState {
    private final AppointmentStatus status;

    public FinishedState(AppointmentStatus status) {
        this.status = status;
    }

    @Override
    public AppointmentStatus status() {
        return status;
    }
}