package kz.kaznaru.capstone;

import kz.kaznaru.capstone.domain.SlotRepository;
import kz.kaznaru.capstone.infra.InMemorySlotRepository;

/** Жад режимі ортақ контракттан өтеді. */
class InMemorySlotRepositoryTest extends SlotRepositoryContract {
    @Override
    protected SlotRepository newRepository() {
        return new InMemorySlotRepository();
    }
}
