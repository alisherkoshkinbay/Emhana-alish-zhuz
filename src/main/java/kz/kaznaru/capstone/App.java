package kz.kaznaru.capstone;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import kz.kaznaru.capstone.domain.AppointmentRepository;
import kz.kaznaru.capstone.domain.DoctorRepository;
import kz.kaznaru.capstone.domain.PatientRepository;
import kz.kaznaru.capstone.domain.SlotRepository;
import kz.kaznaru.capstone.infra.DemoData;
import kz.kaznaru.capstone.infra.EmailChannel;
import kz.kaznaru.capstone.infra.FileAppointmentRepository;
import kz.kaznaru.capstone.infra.FileSlotRepository;
import kz.kaznaru.capstone.infra.InMemoryAppointmentRepository;
import kz.kaznaru.capstone.infra.InMemoryDoctorRepository;
import kz.kaznaru.capstone.infra.InMemoryPatientRepository;
import kz.kaznaru.capstone.infra.InMemorySlotRepository;
import kz.kaznaru.capstone.infra.TelegramChannel;
import kz.kaznaru.capstone.infra.sms.KazSmsGatewayClient;
import kz.kaznaru.capstone.infra.sms.SmsChannelAdapter;
import kz.kaznaru.capstone.service.BookingService;
import kz.kaznaru.capstone.service.ClinicFacade;
import kz.kaznaru.capstone.service.QueueService;
import kz.kaznaru.capstone.service.ReminderService;
import kz.kaznaru.capstone.service.ScheduleService;
import kz.kaznaru.capstone.service.access.AccessProxy;
import kz.kaznaru.capstone.service.access.ClinicActions;
import kz.kaznaru.capstone.service.access.CurrentUser;
import kz.kaznaru.capstone.service.access.DirectClinicActions;
import kz.kaznaru.capstone.service.command.CommandHistory;
import kz.kaznaru.capstone.service.event.EventPublisher;
import kz.kaznaru.capstone.service.notify.PatientNotifier;
import kz.kaznaru.capstone.service.notify.ReminderChannelFactory;
import kz.kaznaru.capstone.service.queue.PriorityQueueOrder;
import kz.kaznaru.capstone.service.queue.QueueBoard;
import kz.kaznaru.capstone.service.report.CsvScheduleReport;
import kz.kaznaru.capstone.service.report.TextScheduleReport;
import kz.kaznaru.capstone.service.rules.BookingRule;
import kz.kaznaru.capstone.service.rules.NoTimeClashRule;
import kz.kaznaru.capstone.service.rules.NotInPastRule;
import kz.kaznaru.capstone.service.rules.SlotIsFreeRule;
import kz.kaznaru.capstone.ui.ConsoleUi;

/** Composition root: the ONLY place allowed to wire concrete classes together. */
public final class App {
    private App() { }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        Path dataDir = List.of(args).contains("--storage=file") ? Path.of("data") : null;
        run(System.in, out, Clock.systemDefaultZone(), dataDir);
    }

    static void run(InputStream input, PrintStream out, Clock clock) {
        run(input, out, clock, null);
    }

    /** @param dataDir деректер папкасы (файл режимі) немесе null (жад режимі). */
    static void run(InputStream input, PrintStream out, Clock clock, Path dataDir) {
        DoctorRepository doctors = new InMemoryDoctorRepository();
        PatientRepository patients = new InMemoryPatientRepository();
        SlotRepository slots = dataDir == null ? new InMemorySlotRepository()
            : new FileSlotRepository(dataDir.resolve("slots.tsv"));
        AppointmentRepository appointments = dataDir == null ? new InMemoryAppointmentRepository()
            : new FileAppointmentRepository(dataDir.resolve("appointments.tsv"));
        out.println("Сақтау: " + (dataDir == null ? "жадта (бағдарлама жабылғанда өшеді)" : "файлда — " + dataDir));
        DemoData.seed(doctors, patients, slots, clock);

        KazSmsGatewayClient smsGateway = new KazSmsGatewayClient(out);
        ReminderChannelFactory channels = new ReminderChannelFactory()
            .register("SMS", () -> new SmsChannelAdapter(smsGateway, "KAZCLINIC"))
            .register("TELEGRAM", () -> new TelegramChannel(out))
            .register("EMAIL", () -> new EmailChannel(out));

        EventPublisher events = new EventPublisher();
        QueueBoard board = new QueueBoard();
        events.subscribe(board);
        events.subscribe(new PatientNotifier(patients, doctors, channels));

        BookingRule rules = BookingRule.chain(new SlotIsFreeRule(), new NotInPastRule(clock),
            new NoTimeClashRule(appointments));
        BookingService booking = new BookingService(doctors, patients, slots, appointments, events, clock, rules);
        QueueService queue = new QueueService(appointments, doctors, events, clock,
            new PriorityQueueOrder(Set.of(3L)));
        ReminderService reminders = new ReminderService(appointments, patients, doctors, channels, clock,
            Duration.ofHours(24));
        ScheduleService schedule = new ScheduleService(doctors, patients, slots, appointments,
            List.of(new TextScheduleReport(), new CsvScheduleReport()));

        CommandHistory history = new CommandHistory();
        CurrentUser user = new CurrentUser();
        ClinicActions actions = new AccessProxy(new DirectClinicActions(booking, queue, reminders, history), booking, user);

        ClinicFacade clinic = new ClinicFacade(booking, schedule, board, actions, user);

        new ConsoleUi(clinic, new Scanner(input, StandardCharsets.UTF_8), out).run();
    }
}
