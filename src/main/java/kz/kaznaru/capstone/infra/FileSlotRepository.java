package kz.kaznaru.capstone.infra;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import kz.kaznaru.capstone.domain.SlotRepository;
import kz.kaznaru.capstone.domain.TimeSlot;

/**
 * Слоттарды мәтіндік файлда сақтайды: id, дәрігер, басталуы, ұзақтығы (минут), кім алған.
 * Іске қосқанда файлды оқиды, әр өзгерістен кейін файлды қайта жазады.
 */
public class FileSlotRepository implements SlotRepository {
    private final Path file;
    private final Map<Long, TimeSlot> store = new LinkedHashMap<>();
    private long next = 1;

    public FileSlotRepository(Path file) {
        this.file = file;
        load();
    }

    @Override
    public long nextId() {
        return next++;
    }

    @Override
    public void save(TimeSlot slot) {
        store.put(slot.id(), slot);
        next = Math.max(next, slot.id() + 1);
        persist();
    }

    @Override
    public Optional<TimeSlot> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<TimeSlot> findByDoctor(long doctorId) {
        return store.values().stream()
            .filter(s -> s.doctorId() == doctorId)
            .sorted(Comparator.comparing(TimeSlot::start))
            .toList();
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) {
                    TimeSlot s = parse(line);
                    store.put(s.id(), s);
                    next = Math.max(next, s.id() + 1);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Слоттар файлын оқу мүмкін болмады: " + file, e);
        }
    }

    private void persist() {
        List<String> lines = store.values().stream().map(FileSlotRepository::format).toList();
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Слоттар файлына жазу мүмкін болмады: " + file, e);
        }
    }

    private static String format(TimeSlot s) {
        return String.join("\t", String.valueOf(s.id()), String.valueOf(s.doctorId()), s.start().toString(),
            String.valueOf(Duration.between(s.start(), s.end()).toMinutes()),
            s.appointmentId().map(String::valueOf).orElse(""));
    }

    private static TimeSlot parse(String line) {
        String[] f = line.split("\t", -1);
        TimeSlot s = new TimeSlot(Long.parseLong(f[0]), Long.parseLong(f[1]), LocalDateTime.parse(f[2]),
            Duration.ofMinutes(Long.parseLong(f[3])));
        if (!f[4].isEmpty()) {
            s.occupy(Long.parseLong(f[4]));
        }
        return s;
    }
}