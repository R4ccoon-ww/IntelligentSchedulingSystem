package com.scheduling.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ReproducibilityTest {

    @Test
    void twoRunsProduceIdenticalScheduleJson(@TempDir Path output) throws Exception {
        Path input = Path.of("src/test/resources");
        LocalDate weekStart = LocalDate.of(2026, 8, 24);
        SchedulingCli cli = new SchedulingCli();

        Path run1 = output.resolve("run1");
        Path run2 = output.resolve("run2");
        Files.createDirectories(run1);
        Files.createDirectories(run2);

        cli.runScheduling(input, run1, weekStart, 20, new TimefoldStrategy());
        cli.runScheduling(input, run2, weekStart, 20, new TimefoldStrategy());

        assertThat(Files.readString(run1.resolve("schedule.json")))
                .isEqualTo(Files.readString(run2.resolve("schedule.json")));
    }
}
