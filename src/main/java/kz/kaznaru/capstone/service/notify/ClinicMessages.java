package kz.kaznaru.capstone.service.notify;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import kz.kaznaru.capstone.domain.DoctorRepository;

/**
 * Пациентке баратын барлық хабарлама мәтіндері бір жерде және бір тілде (қазақша).
 * Уақыт форматы мен дәрігердің атауы да осында бір рет анықталады.
 */
public class ClinicMessages {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd.MM HH:mm");

    private final DoctorRepository doctors;

    public ClinicMessages(DoctorRepository doctors) {
        this.doctors = doctors;
    }

    public String booked(LocalDateTime start, long doctorId) {
        return "Сіз " + start.format(TIME) + " " + doctor(doctorId) + " қабылдауына жазылдыңыз.";
    }

    public String cancelled(LocalDateTime start, long doctorId) {
        return start.format(TIME) + " " + doctor(doctorId) + " қабылдауына жазылу жойылды.";
    }

    public String restored(LocalDateTime start, long doctorId) {
        return start.format(TIME) + " " + doctor(doctorId) + " қабылдауына жазылу қалпына келтірілді.";
    }

    public String called(String ticket, String room) {
        return "Талон " + ticket + ": " + room + "-кабинетке кіріңіз.";
    }

    public String reminder(LocalDateTime start, long doctorId) {
        return "Еске салу: " + start.format(TIME) + " " + doctor(doctorId) + " қабылдауы.";
    }

    /** Дәрігердің аты мен кабинеті, мысалы: «Др. Асқар Ахметов (101-кабинет)». */
    private String doctor(long doctorId) {
        return doctors.findById(doctorId)
            .map(d -> d.fullName() + " (" + d.room() + "-кабинет)")
            .orElse("дәрігер");
    }
}
