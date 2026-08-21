package com.scheduling.cli;

import com.scheduling.demand.DemandService;
import com.scheduling.domain.ShiftSlot;
import com.scheduling.io.InputData;
import com.scheduling.io.InputLoader;
import com.scheduling.validator.ValidationReport;
import com.scheduling.validator.ValidatorService;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AnalysisReportTest {

    @Test
    void rendersSatisfactionRateViolationsAndSuggestions() throws Exception {
        Path input = Path.of("src/test/resources");
        LocalDate weekStart = LocalDate.of(2026, 8, 24);
        InputData data = new InputLoader().load(input);
        List<ShiftSlot> slots = new DemandService().plan(data.traffic(), data.shifts(), weekStart, 20);
        List<ShiftSlot> solved = new GreedyStrategy()
                .solve(slots, data.employees(), data.leaves(), data.laborRules());

        ValidationReport report = new ValidatorService()
                .validate(solved, data.employees(), data.leaves(), data.laborRules());

        String text = new AnalysisReport().render(solved, report);

        assertThat(text).contains("满足率", "优化建议", "硬约束违规");
        assertThat(text).contains(report.breakdown().toText());
    }
}
