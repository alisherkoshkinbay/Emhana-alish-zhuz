package kz.kaznaru.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;
import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.service.QueueService;
import kz.kaznaru.capstone.service.queue.FifoQueueOrder;
import kz.kaznaru.capstone.service.queue.PriorityQueueOrder;
import org.junit.jupiter.api.Test;

/** Strategy: бір кезекті екі түрлі тәртіппен сұрыптау. */
class QueueOrderTest {
    private final Fixture f = new Fixture();

    /** 1-пациент бірінші келді, 3-пациент (басымдығы бар) екінші келді. */
    private List<Appointment> arrive() {
        Appointment first = new Appointment(100, 1, 1, 1, Fixture.NOW.plusMinutes(60), "");
        Appointment second = new Appointment(101, 3, 1, 2, Fixture.NOW.plusMinutes(80), "");
        first.checkIn("A-001", Fixture.NOW.minusMinutes(10));
        second.checkIn("A-002", Fixture.NOW.minusMinutes(5));
        return List.of(second, first);
    }

    @Test
    void fifoCallsWhoCameFirst() {
        List<Appointment> sorted = arrive().stream().sorted(new FifoQueueOrder().comparator()).toList();
        assertEquals(List.of("A-001", "A-002"), sorted.stream().map(Appointment::ticket).toList());
    }

    @Test
    void priorityPatientGoesFirst() {
        PriorityQueueOrder order = new PriorityQueueOrder(Set.of(3L));
        List<Appointment> sorted = arrive().stream().sorted(order.comparator()).toList();
        assertEquals(List.of("A-002", "A-001"), sorted.stream().map(Appointment::ticket).toList());
        assertEquals("Басымдық бойынша", order.name());
    }

    @Test
    void queueServiceUsesGivenStrategy() {
        QueueService priority = new QueueService(f.appointments, f.doctors, f.events, f.clock,
            new PriorityQueueOrder(Set.of(3L)));
        Appointment a = f.book(1, 1, 0);
        Appointment b = f.book(3, 1, 1);
        priority.checkIn(a.id());
        priority.checkIn(b.id());
        assertEquals(b.id(), priority.callNext(1).orElseThrow().id(), "3-пациент кезектен тыс кіреді");
        assertEquals("Келу реті бойынша", new FifoQueueOrder().name());
    }
}
