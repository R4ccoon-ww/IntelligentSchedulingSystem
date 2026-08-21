package com.scheduling.validator;

import com.scheduling.domain.Employee;
import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class PreferenceScorerTest {

    private final LocalDate monday = LocalDate.of(2026, 8, 24);
    private final LocalDate sunday = LocalDate.of(2026, 8, 30);
    private final Shift shift = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));

    private long nextId = 0L;

    private ShiftSlot slotOn(long id, LocalDate day, Employee employee) {
        ShiftSlot slot = new ShiftSlot(id, day, shift, "收银",
                LocalDateTime.of(day, LocalTime.of(8, 0)), LocalDateTime.of(day, LocalTime.of(16, 0)));
        slot.setEmployee(employee);
        return slot;
    }

    @Test
    void matchingPreferredShiftTypeCountsS1() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of("早班"), Set.of(), "");
        PreferenceScorer scorer = new PreferenceScorer();

        assertThat(scorer.s1(List.of(slotOn(nextId++, monday, alice)))).isEqualTo(1);
    }

    @Test
    void nonMatchingShiftTypeCountsNothingForS1() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of("晚班"), Set.of(), "");
        PreferenceScorer scorer = new PreferenceScorer();

        assertThat(scorer.s1(List.of(slotOn(nextId++, monday, alice)))).isEqualTo(0);
    }

    @Test
    void freePreferredRestDayCountsS2() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(DayOfWeek.SUNDAY), "");
        PreferenceScorer scorer = new PreferenceScorer();

        List<ShiftSlot> slots = List.of(slotOn(nextId++, monday, alice));
        assertThat(scorer.s2(slots, List.of(alice))).isEqualTo(1);
    }

    @Test
    void workedPreferredRestDayCountsNothingForS2() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(DayOfWeek.SUNDAY), "");
        PreferenceScorer scorer = new PreferenceScorer();

        List<ShiftSlot> slots = List.of(slotOn(nextId++, sunday, alice));
        assertThat(scorer.s2(slots, List.of(alice))).isEqualTo(0);
    }

    @Test
    void employeeWithoutSlotsDoesNotCountForS2() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(DayOfWeek.SUNDAY), "");
        PreferenceScorer scorer = new PreferenceScorer();

        assertThat(scorer.s2(List.of(), List.of(alice))).isEqualTo(0);
    }
}
