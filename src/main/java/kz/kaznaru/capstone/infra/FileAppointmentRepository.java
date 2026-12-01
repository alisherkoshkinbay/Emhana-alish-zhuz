package kz.kaznaru.capstone.infra;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import kz.kaznaru.capstone.domain.Appointment;
import kz.kaznaru.capstone.domain.AppointmentRepository;
import kz.kaznaru.capstone.domain.AppointmentStatus;

/**
 * Жазылуларды мәтіндік файлда сақтайды: бір жол — бір жазылу, өрістер табпен бөлінген.
 * Іске қосқанда файлды оқиды, әр өзгерістен кейін файлды қайта жазады.
 */
public class FileAppointmentRepository implements AppointmentRepository {
    private final Path file;
    private final Map<Long, Appointment> store = new LinkedHashMap<>();
    private long next = 1;

    public FileAppointmentRepository(Path file) {
        this.file = file;
        load();
    }

    @Override
    public long nextId() {
        return next++;
    }

    @Override
    public void save(Appointment appointment) {
        store.put(appointment.id(), appointment);
        next = Math.max(next, appointment.id() + 1);
        persist();
    }

    @Override
    public Optional<Appointment> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Appointment> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<Appointment> findByDoctor(long doctorId) {
        return store.values().stream().filter(a -> a.doctorId() == doctorId).toList();
    }

    @Override
    public List<Appointment> findByPatient(long patientId) {
        return store.values().stream().filter(a -> a.patientId() == patientId).toList();
    }

    @Override
    public void delete(long id) {
        store.remove(id);
        persist();
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) {
                    Appointment a = parse(line);
                    store.put(a.id(), a);
                    next = Math.max(next, a.id() + 1);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Жазылулар файлын оқу мүмкін болмады: " + file, e);
        }
    }

    private void persist() {
        List<String> lines = store.values().stream().map(FileAppointmentRepository::format).toList();
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Жазылулар файлына жазу мүмкін болмады: " + file, e);
        }
    }

    private static String format(Appointment a) {
        return String.join("\t", String.valueOf(a.id()), String.valueOf(a.patientId()),
            String.valueOf(a.doctorId()), String.valueOf(a.slotId()), a.start().toString(),
            a.status().name(), a.ticket() == null ? "" : a.ticket(),
            a.checkedInAt() == null ? "" : a.checkedInAt().toString(),
            String.valueOf(a.reminderSent()), a.complaint().replaceAll("[\\t\\r\\n]", " "));
    }

    private static Appointment parse(String line) {
        String[] f = line.split("\t", -1);
        return Appointment.restore(Long.parseLong(f[0]), Long.parseLong(f[1]), Long.parseLong(f[2]),
            Long.parseLong(f[3]), LocalDateTime.parse(f[4]), f[9], AppointmentStatus.valueOf(f[5]),
            f[6].isEmpty() ? null : f[6], f[7].isEmpty() ? null : LocalDateTime.parse(f[7]),
            Boolean.parseBoolean(f[8]));
    }
}