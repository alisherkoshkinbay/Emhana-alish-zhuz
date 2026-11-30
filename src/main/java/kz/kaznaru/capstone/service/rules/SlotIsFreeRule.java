package kz.kaznaru.capstone.service.rules;

import kz.kaznaru.capstone.domain.ClinicException;
import kz.kaznaru.capstone.domain.Patient;
import kz.kaznaru.capstone.domain.TimeSlot;

/** Слот бос болуы керек. */
public class SlotIsFreeRule extends BookingRule {
    @Override
    protected void verify(Patient patient, TimeSlot slot) {
        if (!slot.isFree()) {
            throw new ClinicException("Слот бос емес");
        }
    }
}
