package kz.kaznaru.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.domain.ClinicException;
import kz.kaznaru.capstone.domain.Patient;
import kz.kaznaru.capstone.domain.TimeSlot;
import kz.kaznaru.capstone.service.rules.BookingRule;
import kz.kaznaru.capstone.service.rules.NotInPastRule;
import kz.kaznaru.capstone.service.rules.SlotIsFreeRule;
import org.junit.jupiter.api.Test;

/** Chain of Responsibility: ережелер ретімен тексеріледі, біреуі құласа — тізбек тоқтайды. */
class BookingRuleChainTest {
    private final Fixture f = new Fixture();
    private final Patient patient = new Patient(1, "Айгерім", "87011112233", "a@mail.kz", "SMS");

    /** Тест үшін: қай ереже шақырылғанын жазып отырады. */
    private static BookingRule spy(String name, List<String> log) {
        return new BookingRule() {
            @Override
            protected void verify(Patient p, TimeSlot s) {
                log.add(name);
            }
        };
    }

    @Test
    void rulesRunInOrder() {
        List<String> log = new ArrayList<>();
        BookingRule.chain(spy("A", log), spy("B", log), spy("C", log)).check(patient, f.freeSlot(1, 0));
        assertEquals(List.of("A", "B", "C"), log);
    }

    @Test
    void chainStopsAtFirstFailingRule() {
        List<String> log = new ArrayList<>();
        TimeSlot past = new TimeSlot(999, 1, Fixture.NOW.minusHours(1), Duration.ofMinutes(20));
        BookingRule chain = BookingRule.chain(spy("A", log), new NotInPastRule(f.clock), spy("B", log));
        assertThrows(ClinicException.class, () -> chain.check(patient, past));
        assertEquals(List.of("A"), log, "құлаған ережеден кейінгілер шақырылмауы керек");
    }

    @Test
    void occupiedSlotIsRejected() {
        Appointment booked = f.book(2, 1, 0);
        TimeSlot slot = f.slots.findById(booked.slotId()).orElseThrow();
        assertThrows(ClinicException.class, () -> new SlotIsFreeRule().check(patient, slot));
    }
}
