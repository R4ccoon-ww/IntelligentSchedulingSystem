package com.scheduling.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

    @Test
    void parsesAllArguments() {
        SchedulingCli.CliOptions opts = SchedulingCli.CliOptions.parse(new String[]{
                "--input", "in", "--output", "out", "--week-start", "2026-08-24",
                "--capacity", "30", "--strategy", "timefold"
        });

        assertThat(opts.inputDir()).isEqualTo(Path.of("in"));
        assertThat(opts.outputDir()).isEqualTo(Path.of("out"));
        assertThat(opts.weekStart()).isEqualTo(LocalDate.of(2026, 8, 24));
        assertThat(opts.capacity()).isEqualTo(30);
        assertThat(opts.strategy()).isInstanceOf(TimefoldStrategy.class);
    }

    @Test
    void appliesDefaults() {
        SchedulingCli.CliOptions opts = SchedulingCli.CliOptions.parse(new String[]{"--input", "in"});

        assertThat(opts.outputDir()).isEqualTo(Path.of("in"));
        assertThat(opts.capacity()).isEqualTo(20);
        assertThat(opts.strategy()).isInstanceOf(GreedyStrategy.class);
        assertThat(opts.weekStart()).isNotNull();
    }

    @Test
    void rejectsMissingInput() {
        assertThatThrownBy(() -> SchedulingCli.CliOptions.parse(new String[]{}))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("--input");
    }

    @Test
    void rejectsUnknownOption() {
        assertThatThrownBy(() -> SchedulingCli.CliOptions.parse(new String[]{"--input", "in", "--bogus", "x"}))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("未知参数");
    }

    @Test
    void rejectsUnknownStrategy() {
        assertThatThrownBy(() -> SchedulingCli.CliOptions.parse(new String[]{"--input", "in", "--strategy", "foo"}))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("未知策略");
    }

    @Test
    void rejectsMissingOptionValue() {
        assertThatThrownBy(() -> SchedulingCli.CliOptions.parse(new String[]{"--input"}))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("缺少取值");
    }
}
