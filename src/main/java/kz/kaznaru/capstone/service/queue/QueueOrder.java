package kz.kaznaru.capstone.service.queue;

import java.util.Comparator;

import kz.kaznaru.capstone.domain.Appointment;

/** Strategy (5-дәріс): кезектегі пациенттерді қандай тәртіппен шақыру керек. */
public interface QueueOrder {
    Comparator<Appointment> comparator();

    String name();
}
