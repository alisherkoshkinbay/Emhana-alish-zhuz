package kz.kaznaru.capstone.service.rules;

import java.time.Clock;
import java.time.LocalDateTime;

import kz.kaznaru.capstone.domain.ClinicException;
import kz.kaznaru.capstone.domain.Patient;
import kz.kaznaru.capstone.domain.TimeSlot;

/** Өткен уақытқа жазылуға болмайды. */
public class NotInPastRule extends BookingRule {
    private final Clock clock;

    public NotInPastRule(Clock clock) {
        this.clock = clock;
    }

    @Override
    protected void verify(Patient patient, TimeSlot slot) {
        if (!slot.start().isAfter(LocalDateTime.now(clock))) {
            throw new ClinicException("Өткен уақытқа жазылуға болмайды");
        }
    }
}
