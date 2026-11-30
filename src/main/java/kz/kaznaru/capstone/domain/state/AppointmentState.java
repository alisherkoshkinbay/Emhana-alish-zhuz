package kz.kaznaru.capstone.domain.state;

import kz.kaznaru.capstone.domain.AppointmentStatus;

/**
 * State (5-дәріс): жазылудың бір күйі. Әр күй өзінде қандай әрекетке рұқсат барын біледі
 * және келесі күйді қайтарады. Рұқсат етілмеген әрекет — әдепкі бойынша қате.
 */
public abstract class AppointmentState {

    public abstract AppointmentStatus status();

    public AppointmentState cancel() {
        throw reject("бас тарту");
    }

    public AppointmentState checkIn() {
        throw reject("келгенін белгілеу");
    }

    public AppointmentState call() {
        throw reject("шақыру");
    }

    public AppointmentState complete() {
        throw reject("аяқтау");
    }

    public AppointmentState markNoShow() {
        throw reject("«Келмеді» деп белгілеу");
    }

    /** Слотты алып тұратын күй ме. */
    public boolean isActive() {
        return false;
    }

    private IllegalStateException reject(String action) {
        return new IllegalStateException("«" + status().label() + "» күйінде " + action + " мүмкін емес");
    }

    /** Undo үшін: сақталған күй атауынан күй объектісін қайта жасайды. */
    public static AppointmentState of(AppointmentStatus status) {
        return switch (status) {
            case BOOKED -> new BookedState();
            case WAITING -> new WaitingState();
            case IN_PROGRESS -> new InProgressState();
            case COMPLETED, CANCELLED, NO_SHOW -> new FinishedState(status);
        };
    }
}