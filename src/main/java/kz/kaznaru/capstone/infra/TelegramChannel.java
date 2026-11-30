package kz.kaznaru.capstone.infra;

import java.io.PrintStream;

import kz.kaznaru.capstone.domain.Patient;
import kz.kaznaru.capstone.service.notify.ReminderChannel;

/**
 * Telegram арнасы (US-10). Оқу жобасында Telegram Bot API орнына берілген ағынға жазады.
 * Жаңа арна қосу үшін тек осы класс және App-та бір тіркеу жолы керек.
 */
public class TelegramChannel implements ReminderChannel {
    private final PrintStream out;

    public TelegramChannel(PrintStream out) {
        this.out = out;
    }

    @Override
    public String code() {
        return "TELEGRAM";
    }

    @Override
    public boolean send(Patient to, String message) {
        if (to.phone() == null || to.phone().isBlank()) {
            return false;
        }
        out.println("  [TELEGRAM → " + to.phone() + "] " + message);
        return true;
    }
}
