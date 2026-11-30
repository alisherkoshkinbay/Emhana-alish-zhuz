package kz.kaznaru.capstone.service.queue;

import java.util.Comparator;
import java.util.Set;

import kz.kaznaru.capstone.domain.Appointment;

/**
 * Басымдығы бар пациенттер (жүкті әйелдер, мүмкіндігі шектеулі адамдар, 65 жастан асқандар)
 * кезектен тыс кіреді; қалғандары келу реті бойынша.
 */
public class PriorityQueueOrder implements QueueOrder {
    private final Set<Long> priorityPatients;

    public PriorityQueueOrder(Set<Long> priorityPatients) {
        this.priorityPatients = Set.copyOf(priorityPatients);
    }

    @Override
    public Comparator<Appointment> comparator() {
        Comparator<Appointment> priorityFirst =
            Comparator.comparing(a -> !priorityPatients.contains(a.patientId()));
        return priorityFirst.thenComparing(Appointment::checkedInAt);
    }

    @Override
    public String name() {
        return "Басымдық бойынша";
    }
}
