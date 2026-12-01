package kz.kaznaru.capstone;

import kz.kaznaru.capstone.domain.AppointmentRepository;
import kz.kaznaru.capstone.infra.InMemoryAppointmentRepository;

/** Жад режимі ортақ контракттан өтеді. */
class InMemoryAppointmentRepositoryTest extends AppointmentRepositoryContract {
    @Override
    protected AppointmentRepository newRepository() {
        return new InMemoryAppointmentRepository();
    }
}
