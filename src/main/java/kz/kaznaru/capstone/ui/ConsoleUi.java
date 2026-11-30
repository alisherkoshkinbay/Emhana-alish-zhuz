package kz.kaznaru.capstone.ui;

import java.io.PrintStream;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import kz.kaznaru.capstone.domain.ClinicException;
import kz.kaznaru.capstone.domain.Doctor;
import kz.kaznaru.capstone.domain.TimeSlot;
import kz.kaznaru.capstone.service.ClinicFacade;
import kz.kaznaru.capstone.service.access.Role;

/** Консоль мәзірі. Тек ClinicFacade арқылы жұмыс істейді; бизнес-логика мұнда жоқ. */
public class ConsoleUi {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd.MM HH:mm");

    private final ClinicFacade clinic;
    private final Scanner in;
    private final PrintStream out;

    public ConsoleUi(ClinicFacade clinic, Scanner in, PrintStream out) {
        this.clinic = clinic;
        this.in = in;
        this.out = out;
    }

    public void run() {
        while (true) {
            printMenu();
            String choice = readLine("> ");
            if (choice == null || "0".equals(choice)) {
                out.println("Сау болыңыз!");
                return;
            }
            try {
                handle(choice);
            } catch (ClinicException | IllegalStateException | IllegalArgumentException e) {
                out.println("! " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        out.println();
        out.println("Қазір жүйеде: " + clinic.currentUser());
        out.println("1) Дәрігерлер  2) Бос слоттар  3) Жазылу  4) Бас тарту  5) Undo");
        out.println("6) Check-in  7) Келесі пациент  8) Аяқтау  9) Кезек экраны");
        out.println("10) Еске салғыштар  11) Дәрігер кестесі  12) Келмеді  13) Кіру  0) Шығу");
    }

    private void handle(String choice) {
        switch (choice) {
            case "1" -> clinic.doctors().forEach(this::printDoctor);
            case "2" -> clinic.freeSlots(readLong("Дәрігер id: ")).forEach(this::printSlot);
            case "3" -> {
                long id = clinic.book(readLong("Пациент id: "), readLong("Слот id: "), readLine("Шағым: ")).id();
                out.println("Жазылу #" + id + " құрылды.");
            }
            case "4" -> {
                clinic.cancel(readLong("Жазылу id: "));
                out.println("Жазылудан бас тартылды.");
            }
            case "5" -> out.println(clinic.undo().map(d -> "Кері қайтарылды: " + d)
                .orElse("Кері қайтаратын әрекет жоқ."));
            case "6" -> out.println("Талон: " + clinic.checkIn(readLong("Жазылу id: ")));
            case "7" -> out.println(clinic.callNext(readLong("Дәрігер id: "))
                .map(a -> "Шақырылды: " + a.ticket()).orElse("Кезек бос."));
            case "8" -> {
                clinic.complete(readLong("Жазылу id: "));
                out.println("Қабылдау аяқталды.");
            }
            case "9" -> clinic.queueScreen().forEach(out::println);
            case "10" -> out.println("Жіберілген еске салғыштар: " + clinic.sendReminders());
            case "11" -> out.print(clinic.doctorSchedule(readLong("Дәрігер id: "),
                readLine("Формат " + clinic.scheduleFormats() + ": ")));
            case "12" -> {
                clinic.markNoShow(readLong("Жазылу id: "));
                out.println("«Келмеді» деп белгіленді.");
            }
            case "13" -> login();
            default -> out.println("Белгісіз пункт.");
        }
    }

    private void login() {
        long role = readLong("Рөл (1 — Тіркеуші, 2 — Пациент, 3 — Дәрігер): ");
        switch ((int) role) {
            case 1 -> clinic.login(Role.RECEPTIONIST, 0);
            case 2 -> clinic.login(Role.PATIENT, readLong("Пациент id: "));
            case 3 -> clinic.login(Role.DOCTOR, readLong("Дәрігер id: "));
            default -> throw new IllegalArgumentException("Белгісіз рөл");
        }
        out.println("Кірдіңіз: " + clinic.currentUser());
    }

    private void printDoctor(Doctor d) {
        out.println("  " + d.id() + ". " + d.fullName() + " — " + d.specialty() + ", " + d.room() + "-каб.");
    }

    private void printSlot(TimeSlot s) {
        out.println("  слот " + s.id() + ": " + s.start().format(TIME));
    }

    private String readLine(String prompt) {
        out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }

    private long readLong(String prompt) {
        String line = readLine(prompt);
        try {
            return Long.parseLong(line == null ? "" : line);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Сан енгізіңіз");
        }
    }
}