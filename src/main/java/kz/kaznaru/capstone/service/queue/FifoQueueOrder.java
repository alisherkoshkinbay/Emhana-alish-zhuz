package kz.kaznaru.capstone.service.queue;

import java.util.Comparator;

import kz.kaznaru.capstone.domain.Appointment;

/** Кім бұрын келсе, сол бұрын кіреді. */
public class FifoQueueOrder implements QueueOrder {
    @Override
    public Comparator<Appointment> comparator() {
        return Comparator.comparing(Appointment::checkedInAt);
    }

    @Override
    public String name() {
        return "Келу реті бойынша";
    }
}
