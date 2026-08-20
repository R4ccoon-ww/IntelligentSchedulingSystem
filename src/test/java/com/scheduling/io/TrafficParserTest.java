package com.scheduling.io;

import com.scheduling.domain.TrafficEntry;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TrafficParserTest {

    private final TrafficParser parser = new TrafficParser();

    @Test
    void parsesFourWeeksOfTraffic() throws IOException {
        Path file = Path.of("src/test/resources/traffic.csv");

        List<TrafficEntry> traffic = parser.parse(file);

        assertThat(traffic).hasSize(28);

        TrafficEntry first = traffic.get(0);
        assertThat(first.date()).isEqualTo(LocalDate.of(2026, 7, 27));
        assertThat(first.timeBucket()).isEqualTo("08:00-09:00");
        assertThat(first.count()).isEqualTo(120);

        TrafficEntry secondWeekStart = traffic.get(7);
        assertThat(secondWeekStart.date()).isEqualTo(LocalDate.of(2026, 8, 3));
        assertThat(secondWeekStart.timeBucket()).isEqualTo("08:00-09:00");
        assertThat(secondWeekStart.count()).isEqualTo(127);

        TrafficEntry last = traffic.get(27);
        assertThat(last.date()).isEqualTo(LocalDate.of(2026, 8, 23));
        assertThat(last.timeBucket()).isEqualTo("08:00-09:00");
        assertThat(last.count()).isEqualTo(147);
    }
}
