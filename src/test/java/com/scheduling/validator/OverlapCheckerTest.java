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

class OverlapCheckerTest {

    private final LocalDate date = LocalDate.of(2026, 8, 24);
    private final Shift shift = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));

    private ShiftSlot slot(long id, LocalDateTime start, LocalDateTime end, Employee employee) {
        ShiftSlot slot = new ShiftSlot(id, date, shift, "收银", start, end);
        slot.setEmployee(employee);
        return slot;
    }

    @Test
    void sameEmployeeOverlappingSlotsReportH3Violation() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot morning = slot(1L, LocalDateTime.of(2026, 8, 24, 8, 0),
                LocalDateTime.of(2026, 8, 24, 16, 0), alice);
        ShiftSlot midday = slot(2L, LocalDateTime.of(2026, 8, 24, 12, 0),
                LocalDateTime.of(2026, 8, 24, 20, 0), alice);
        OverlapChecker checker = new OverlapChecker();

        List<Violation> violations = checker.check(List.of(morning, midday));

        assertThat(violations).hasSize(1);
        assertThat(violations.get(0).constraintId()).isEqualTo("H3");
        assertThat(violations.get(0).toLine()).contains("与另一槽位时间重叠");
    }

    @Test
    void identicalTimesForSameEmployeeOverlap() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot a = slot(1L, LocalDateTime.of(2026, 8, 24, 8, 0),
                LocalDateTime.of(2026, 8, 24, 16, 0), alice);
        ShiftSlot b = slot(2L, LocalDateTime.of(2026, 8, 24, 8, 0),
                LocalDateTime.of(2026, 8, 24, 16, 0), alice);
        OverlapChecker checker = new OverlapChecker();

        assertThat(checker.check(List.of(a, b))).hasSize(1);
    }

    @Test
    void crossMidnightOverlapUsesAbsoluteTime() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        // 夜班：22:00 -> 次日 06:00
        ShiftSlot night = slot(1L, LocalDateTime.of(2026, 8, 24, 22, 0),
                LocalDateTime.of(2026, 8, 25, 6, 0), alice);
        // 次日早班：04:00 -> 12:00，与夜班在 04:00-06:00 重叠
        ShiftSlot early = slot(2L, LocalDateTime.of(2026, 8, 25, 4, 0),
                LocalDateTime.of(2026, 8, 25, 12, 0), alice);
        OverlapChecker checker = new OverlapChecker();

        assertThat(checker.check(List.of(night, early))).hasSize(1);
    }

    @Test
    void adjacentSlotsDoNotOverlap() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot morning = slot(1L, LocalDateTime.of(2026, 8, 24, 8, 0),
                LocalDateTime.of(2026, 8, 24, 16, 0), alice);
        ShiftSlot evening = slot(2L, LocalDateTime.of(2026, 8, 24, 16, 0),
                LocalDateTime.of(2026, 8, 25, 0, 0), alice);
        OverlapChecker checker = new OverlapChecker();

        assertThat(checker.check(List.of(morning, evening))).isEmpty();
    }

    @Test
    void differentEmployeesMayOverlap() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        Employee bob = new Employee("E002", "Bob", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot a = slot(1L, LocalDateTime.of(2026, 8, 24, 8, 0),
                LocalDateTime.of(2026, 8, 24, 16, 0), alice);
        ShiftSlot b = slot(2L, LocalDateTime.of(2026, 8, 24, 12, 0),
                LocalDateTime.of(2026, 8, 24, 20, 0), bob);
        OverlapChecker checker = new OverlapChecker();

        assertThat(checker.check(List.of(a, b))).isEmpty();
    }
}
