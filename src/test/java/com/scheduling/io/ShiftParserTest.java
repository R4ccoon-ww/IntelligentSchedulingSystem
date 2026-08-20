package com.scheduling.io;

import com.scheduling.domain.Shift;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ShiftParserTest {

    private final ShiftParser parser = new ShiftParser();

    @Test
    void parsesShiftsWithPerSkillHeadcountAndCrossMidnight() throws IOException {
        Path file = Path.of("src/test/resources/shifts.json");

        List<Shift> shifts = parser.parse(file);

        assertThat(shifts).hasSize(2);

        Shift day = shifts.get(0);
        assertThat(day.id()).isEqualTo("morning");
        assertThat(day.name()).isEqualTo("早班");
        assertThat(day.start()).isEqualTo(LocalTime.of(8, 0));
        assertThat(day.end()).isEqualTo(LocalTime.of(16, 0));
        assertThat(day.crossesMidnight()).isFalse();
        assertThat(day.requiredBySkill()).containsExactlyInAnyOrderEntriesOf(
                Map.of("收银", 2, "主管", 1));

        Shift night = shifts.get(1);
        assertThat(night.id()).isEqualTo("night");
        assertThat(night.name()).isEqualTo("夜班");
        assertThat(night.start()).isEqualTo(LocalTime.of(22, 0));
        assertThat(night.end()).isEqualTo(LocalTime.of(6, 0));
        assertThat(night.crossesMidnight()).isTrue();
        assertThat(night.requiredBySkill()).containsExactlyInAnyOrderEntriesOf(Map.of("收银", 1));
    }
}
