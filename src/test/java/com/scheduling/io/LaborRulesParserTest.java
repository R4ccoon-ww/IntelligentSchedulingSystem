package com.scheduling.io;

import com.scheduling.domain.LaborRules;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class LaborRulesParserTest {

    private final LaborRulesParser parser = new LaborRulesParser();

    @Test
    void parsesCompleteLaborRules() throws IOException {
        Path file = Path.of("src/test/resources/labor_rules.md");

        LaborRules rules = parser.parse(file);

        assertThat(rules.maxDailyHours()).isEqualTo(10);
        assertThat(rules.maxWeeklyHours()).isEqualTo(48);
        assertThat(rules.maxConsecutiveDays()).isEqualTo(5);
        assertThat(rules.minRestHours()).isEqualTo(12);
        assertThat(rules.minRestDaysPerWeek()).isEqualTo(2);
    }

    @Test
    void fallsBackToDefaultsWhenKeysMissing() throws IOException {
        LaborRules rules = parser.parse(new StringReader("max_daily_hours=9\n"));

        assertThat(rules.maxDailyHours()).isEqualTo(9);
        assertThat(rules.maxWeeklyHours()).isEqualTo(40);
        assertThat(rules.maxConsecutiveDays()).isEqualTo(6);
        assertThat(rules.minRestHours()).isEqualTo(11);
        assertThat(rules.minRestDaysPerWeek()).isEqualTo(1);
    }
}
