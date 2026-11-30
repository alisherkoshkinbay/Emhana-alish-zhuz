package kz.kaznaru.capstone.service.rules;

import kz.kaznaru.capstone.domain.Patient;
import kz.kaznaru.capstone.domain.TimeSlot;

/**
 * Chain of Responsibility: жазылу алдындағы бір тексеріс. Тексеріс өтсе, тізбектегі келесі
 * ережеге береді; өтпесе, ClinicException лақтырады және тізбек тоқтайды.
 */
public abstract class BookingRule {
    private BookingRule next;

    /** Ережелерді берілген ретпен тізбекке жалғайды және біріншісін қайтарады. */
    public static BookingRule chain(BookingRule first, BookingRule... rest) {
        BookingRule current = first;
        for (BookingRule rule : rest) {
            current.next = rule;
            current = rule;
        }
        return first;
    }

    public final void check(Patient patient, TimeSlot slot) {
        verify(patient, slot);
        if (next != null) {
            next.check(patient, slot);
        }
    }

    protected abstract void verify(Patient patient, TimeSlot slot);
}
