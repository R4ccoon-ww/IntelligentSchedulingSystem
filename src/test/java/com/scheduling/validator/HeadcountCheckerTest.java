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

class HeadcountCheckerTest {

    private final LocalDate date = LocalDate.of(2026, 8, 24);
    private final Shift shift = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));

    private ShiftSlot slot(long id, Employee employee) {
        ShiftSlot slot = new ShiftSlot(id, date, shift, "收银",
                LocalDateTime.of(2026, 8, 24, 8, 0), LocalDateTime.of(2026, 8, 24, 16, 0));
        slot.setEmployee(employee);
        return slot;
    }

    @Test
    void unassignedSlotReportsH1Violation() {
        HeadcountChecker checker = new HeadcountChecker();

        List<Violation> violations = checker.check(List.of(slot(1L, null)));

        assertThat(violations).hasSize(1);
        Violation v = violations.get(0);
        assertThat(v.constraintId()).isEqualTo("H1");
        assertThat(v.constraintName()).isEqualTo("人数");
        assertThat(v.severity()).isEqualTo("硬");
        assertThat(v.toLine()).contains("2026-08-24 早班 收银");
    }

    @Test
    void assignedSlotsReportNoViolation() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        HeadcountChecker checker = new HeadcountChecker();

        assertThat(checker.check(List.of(slot(1L, alice)))).isEmpty();
    }

    @Test
    void mixedSlotsReportOnlyUnassigned() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        HeadcountChecker checker = new HeadcountChecker();

        List<Violation> violations = checker.check(List.of(slot(1L, alice), slot(2L, null)));

        assertThat(violations).hasSize(1);
        assertThat(violations.get(0).constraintId()).isEqualTo("H1");
    }
}
