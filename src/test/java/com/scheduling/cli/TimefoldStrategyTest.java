package com.scheduling.cli;

import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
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

class TimefoldStrategyTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 8, 24);

    private final TimefoldStrategy strategy = new TimefoldStrategy();

    private final Shift morning = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));

    @Test
    void sameInputTwiceYieldsIdenticalResult() {
        Employee e1 = new Employee("E001", "张三", Set.of("收银"), Set.of("早班"), Set.of(), "");
        Employee e2 = new Employee("E002", "李四", Set.of("收银"), Set.of(), Set.of(), "");

        List<ShiftSlot> slots = List.of(
                slot(0L, MONDAY),
                slot(1L, MONDAY.plusDays(1)));
        List<Employee> employees = List.of(e1, e2);

        List<ShiftSlot> first = strategy.solve(slots, employees, List.of(), rules());
        List<ShiftSlot> second = strategy.solve(slots, employees, List.of(), rules());

        assertThat(assignmentIds(first)).isEqualTo(assignmentIds(second));
        assertThat(first).allMatch(s -> s.getEmployee() != null);
    }

    private List<String> assignmentIds(List<ShiftSlot> slots) {
        return slots.stream()
                .map(slot -> slot.getEmployee() == null ? null : slot.getEmployee().id())
                .toList();
    }

    private ShiftSlot slot(long id, LocalDate date) {
        return new ShiftSlot(id, date, morning, "收银",
                LocalDateTime.of(date, LocalTime.of(8, 0)),
                LocalDateTime.of(date, LocalTime.of(16, 0)));
    }

    private LaborRules rules() {
        return new LaborRules(8, 40, 6, 11, 1);
    }
}
