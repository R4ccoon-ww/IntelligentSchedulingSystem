package com.scheduling.validator;

import com.scheduling.domain.Employee;
import com.scheduling.domain.Leave;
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

class LeaveCheckerTest {

    private final LocalDate date = LocalDate.of(2026, 8, 24);
    private final Shift shift = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));

    private ShiftSlot slotOn(long id, LocalDate day, Employee employee) {
        ShiftSlot slot = new ShiftSlot(id, day, shift, "收银",
                LocalDateTime.of(day, LocalTime.of(8, 0)), LocalDateTime.of(day, LocalTime.of(16, 0)));
        slot.setEmployee(employee);
        return slot;
    }

    @Test
    void leaveCoveringSlotDateReportsH4Violation() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot slot = slotOn(1L, date, alice);
        Leave leave = new Leave("E001", date, date);
        LeaveChecker checker = new LeaveChecker();

        List<Violation> violations = checker.check(List.of(slot), List.of(leave));

        assertThat(violations).hasSize(1);
        assertThat(violations.get(0).constraintId()).isEqualTo("H4");
        assertThat(violations.get(0).toLine()).contains("请假");
    }

    @Test
    void crossDayLeaveCoveringSlotDateReportsH4Violation() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot slot = slotOn(1L, date.plusDays(1), alice);
        Leave leave = new Leave("E001", date, date.plusDays(2));
        LeaveChecker checker = new LeaveChecker();

        assertThat(checker.check(List.of(slot), List.of(leave))).hasSize(1);
    }

    @Test
    void leaveOutsideSlotDateReportsNoViolation() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot slot = slotOn(1L, date.plusDays(3), alice);
        Leave leave = new Leave("E001", date, date.plusDays(2));
        LeaveChecker checker = new LeaveChecker();

        assertThat(checker.check(List.of(slot), List.of(leave))).isEmpty();
    }

    @Test
    void leaveOfDifferentEmployeeReportsNoViolation() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot slot = slotOn(1L, date, alice);
        Leave leave = new Leave("E002", date, date);
        LeaveChecker checker = new LeaveChecker();

        assertThat(checker.check(List.of(slot), List.of(leave))).isEmpty();
    }

    @Test
    void unassignedSlotOnLeaveReportsNoViolation() {
        ShiftSlot slot = slotOn(1L, date, null);
        Leave leave = new Leave("E001", date, date);
        LeaveChecker checker = new LeaveChecker();

        assertThat(checker.check(List.of(slot), List.of(leave))).isEmpty();
    }
}
