package com.scheduling.validator;

import com.scheduling.domain.Employee;
import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class FairnessScorerTest {

    private final LocalDate monday = LocalDate.of(2026, 8, 24);
    private final LocalDate tuesday = LocalDate.of(2026, 8, 25);
    private final Shift shift = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));

    private long nextId = 0L;

    private ShiftSlot slotOn(LocalDate day, Employee employee) {
        ShiftSlot slot = new ShiftSlot(nextId++, day, shift, "收银",
                LocalDateTime.of(day, LocalTime.of(8, 0)), LocalDateTime.of(day, LocalTime.of(16, 0)));
        slot.setEmployee(employee);
        return slot;
    }

    @Test
    void unequalWeeklyHoursPenalizeByDeviationFromAverage() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        Employee bob = new Employee("E002", "Bob", Set.of("收银"), Set.of(), Set.of(), "");
        FairnessScorer scorer = new FairnessScorer();

        List<ShiftSlot> slots = List.of(
                slotOn(monday, alice),   // 8h
                slotOn(monday, bob),      // 8h
                slotOn(tuesday, bob));    // 8h -> bob 16h，平均 12h：|8-12| + |16-12| = 8

        assertThat(scorer.s3(slots)).isEqualTo(8);
    }

    @Test
    void equalWeeklyHoursHaveNoPenalty() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        Employee bob = new Employee("E002", "Bob", Set.of("收银"), Set.of(), Set.of(), "");
        FairnessScorer scorer = new FairnessScorer();

        List<ShiftSlot> slots = List.of(slotOn(monday, alice), slotOn(monday, bob));

        assertThat(scorer.s3(slots)).isEqualTo(0);
    }

    @Test
    void emptyScheduleHasNoPenalty() {
        FairnessScorer scorer = new FairnessScorer();
        assertThat(scorer.s3(List.of())).isEqualTo(0);
    }
}
