package kz.kaznaru.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import kz.kaznaru.capstone.domain.SlotRepository;
import kz.kaznaru.capstone.domain.TimeSlot;
import kz.kaznaru.capstone.infra.FileSlotRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Файл режимі ортақ контракттан өтеді және слоттардың бос/бос емесін сақтайды. */
class FileSlotRepositoryTest extends SlotRepositoryContract {
    @TempDir
    Path dir;

    @Override
    protected SlotRepository newRepository() {
        return new FileSlotRepository(dir.resolve("slots.tsv"));
    }

    @Test
    void occupationSurvivesRestart() {
        TimeSlot busy = slot(1, NINE);
        busy.occupy(7);
        repo.save(busy);
        TimeSlot free = slot(1, NINE.plusMinutes(20));
        repo.save(free);

        SlotRepository reopened = newRepository();
        assertFalse(reopened.findById(busy.id()).orElseThrow().isFree());
        assertTrue(reopened.findById(free.id()).orElseThrow().isFree());
        assertEquals(free.id() + 1, reopened.nextId());
    }
}
