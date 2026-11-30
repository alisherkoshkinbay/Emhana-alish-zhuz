package kz.kaznaru.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import kz.kaznaru.capstone.domain.AppointmentStatus;
import kz.kaznaru.capstone.domain.Patient;
import kz.kaznaru.capstone.infra.TelegramChannel;
import kz.kaznaru.capstone.service.event.ClinicEvent;
import kz.kaznaru.capstone.service.event.EventType;
import kz.kaznaru.capstone.service.notify.PatientNotifier;
import kz.kaznaru.capstone.service.notify.ReminderChannelFactory;
import org.junit.jupiter.api.Test;

/** US-10: жаңа арна бар кластарды өзгертпей, тек тіркеу арқылы қосылады (кеңейту нүктесі). */
class TelegramChannelTest {
    private final ByteArrayOutputStream buf = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(buf, true, StandardCharsets.UTF_8);
    private final Patient dana = new Patient(5, "Дана Сейітова", "+7 708 555 66 77", "", "telegram");

    @Test
    void factoryCreatesTelegramChannelByPatientPreference() {
        ReminderChannelFactory factory = new ReminderChannelFactory()
            .register("TELEGRAM", () -> new TelegramChannel(out));
        assertEquals("TELEGRAM", factory.create(dana.preferredChannel()).code());
    }

    @Test
    void patientWhoChoseTelegramGetsBookingMessageThere() {
        Fixture f = new Fixture();
        f.patients.save(dana);
        ReminderChannelFactory channels = new ReminderChannelFactory()
            .register("TELEGRAM", () -> new TelegramChannel(out));
        new PatientNotifier(f.patients, f.doctors, channels).onEvent(new ClinicEvent(EventType.BOOKED,
            1, dana.id(), 1, null, "101", Fixture.NOW.plusHours(1), AppointmentStatus.BOOKED));
        String text = buf.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("[TELEGRAM → +7 708 555 66 77]"), text);
        assertTrue(text.contains("жазылдыңыз"), text);
    }

    @Test
    void noPhoneMeansNotDelivered() {
        Patient noPhone = new Patient(6, "Асан", "", "a@mail.kz", "TELEGRAM");
        assertFalse(new TelegramChannel(out).send(noPhone, "сәлем"));
    }
}
