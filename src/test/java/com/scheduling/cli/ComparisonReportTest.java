package com.scheduling.cli;

import com.scheduling.demand.DemandService;
import com.scheduling.domain.ShiftSlot;
import com.scheduling.io.InputData;
import com.scheduling.io.InputLoader;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ComparisonReportTest {

    @Test
    void comparesBothStrategiesOnSampleProblem() throws Exception {
        Path input = Path.of("src/test/resources");
        LocalDate weekStart = LocalDate.of(2026, 8, 24);
        InputData data = new InputLoader().load(input);
        List<ShiftSlot> slots = new DemandService().plan(data.traffic(), data.shifts(), weekStart, 20);

        List<ComparisonReport.StrategyResult> results = new ComparisonReport()
                .compare(slots, data.employees(), data.leaves(), data.laborRules());

        assertThat(results).hasSize(2);
        assertThat(results.get(0).name()).isEqualTo("greedy");
        assertThat(results.get(1).name()).isEqualTo("timefold");
        for (ComparisonReport.StrategyResult result : results) {
            assertThat(result.hardScore()).isGreaterThanOrEqualTo(0);
            assertThat(result.satisfactionRate()).isBetween(0.0, 1.0);
        }

        String rendered = new ComparisonReport().render(results);
        assertThat(rendered).contains("greedy").contains("timefold");
    }
}
