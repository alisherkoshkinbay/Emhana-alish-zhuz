package kz.kaznaru.capstone;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Файл режимі: жазылу бағдарламаны жауып, қайта ашқаннан кейін де орнында. */
class AppFileStorageTest {
    @TempDir
    Path dir;

    private String run(String... lines) {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        App.run(new ByteArrayInputStream(String.join("\n", lines).getBytes(StandardCharsets.UTF_8)),
            new PrintStream(buf, true, StandardCharsets.UTF_8), new Fixture().clock, dir);
        return buf.toString(StandardCharsets.UTF_8);
    }

    @Test
    void bookingSurvivesRestart() {
        String first = run("3", "1", "1", "бас ауруы", "0");
        assertTrue(first.contains("Сақтау: файлда"), first);
        assertTrue(first.contains("Жазылу #1 құрылды."), first);
        assertTrue(Files.exists(dir.resolve("appointments.tsv")));

        String second = run("6", "1", "2", "1", "0");
        assertTrue(second.contains("Талон: A-001"), "қайта ашқанда #1 жазылу табылуы керек: " + second);
        assertTrue(second.contains("  слот 2:"), "1-слот бос емес болып сақталуы керек: " + second);
        assertFalse(second.contains("  слот 1:"), second);
    }

    @Test
    void memoryModeIsDefault() {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        App.run(new ByteArrayInputStream("0".getBytes(StandardCharsets.UTF_8)),
            new PrintStream(buf, true, StandardCharsets.UTF_8), new Fixture().clock);
        assertTrue(buf.toString(StandardCharsets.UTF_8).contains("Сақтау: жадта"));
    }
}