package com.scheduling.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class SchedulingCliTest {

    private final SchedulingCli cli = new SchedulingCli();
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void fullPipelineProducesBothFiles(@TempDir Path output) throws Exception {
        Path input = Path.of("src/test/resources");
        LocalDate weekStart = LocalDate.of(2026, 8, 24);

        cli.runScheduling(input, output, weekStart, 20, new GreedyStrategy());

        Path scheduleJson = output.resolve("schedule.json");
        Path violations = output.resolve("violations.txt");
        assertThat(scheduleJson).exists();
        assertThat(violations).exists();

        JsonNode root = mapper.readTree(Files.readString(scheduleJson));
        assertThat(root.get("weekStart").asText()).isEqualTo("2026-08-24");
        assertThat(root.get("assignments").isArray()).isTrue();
        assertThat(Files.readString(violations)).isNotBlank();
    }
}
