package com.scheduling.io;

import com.scheduling.domain.Leave;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LeaveParserTest {

    private final LeaveParser parser = new LeaveParser();

    @Test
    void parsesCrossDayLeave() throws IOException {
        Path file = Path.of("src/test/resources/leaves.json");

        List<Leave> leaves = parser.parse(file);

        assertThat(leaves).hasSize(1);

        Leave leave = leaves.get(0);
        assertThat(leave.employeeId()).isEqualTo("E001");
        assertThat(leave.startDate()).isEqualTo(LocalDate.of(2026, 8, 24));
        assertThat(leave.endDate()).isEqualTo(LocalDate.of(2026, 8, 26));
    }
}
