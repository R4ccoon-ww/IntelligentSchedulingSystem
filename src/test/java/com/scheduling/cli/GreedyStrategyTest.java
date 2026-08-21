package com.scheduling.cli;

import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;
import com.scheduling.validator.ValidationReport;
import com.scheduling.validator.ValidatorService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class GreedyStrategyTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 8, 24);

    private final GreedyStrategy strategy = new GreedyStrategy();
    private final ValidatorService validator = new ValidatorService();

    private final Shift morning = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));

    @Test
    void producesHardFeasibleAssignment() {
        Employee e1 = new Employee("E001", "张三", Set.of("收银"), Set.of("早班"), Set.of(), "");
        Employee e2 = new Employee("E002", "李四", Set.of("收银"), Set.of(), Set.of(), "");

        List<ShiftSlot> slots = List.of(slot(0L, MONDAY), slot(1L, MONDAY.plusDays(1)));

        List<ShiftSlot> solved = strategy.solve(slots, List.of(e1, e2), List.of(), rules());

        assertThat(solved).allMatch(s -> s.getEmployee() != null);
        ValidationReport report = validator.validate(solved, List.of(e1, e2), List.of(), rules());
        assertThat(report.breakdown().hardScore()).isZero();
    }

    @Test
    void leavesSlotUnassignedWhenOverConstrained() {
        Employee e1 = new Employee("E001", "张三", Set.of("收银"), Set.of(), Set.of(), "");

        // 两个时间重叠的槽位，仅一名员工 → 必有一个留空。
        List<ShiftSlot> slots = List.of(slot(0L, MONDAY), slot(1L, MONDAY));

        List<ShiftSlot> solved = strategy.solve(slots, List.of(e1), List.of(), rules());

        long unassigned = solved.stream().filter(s -> s.getEmployee() == null).count();
        assertThat(unassigned).isEqualTo(1);
        ValidationReport report = validator.validate(solved, List.of(e1), List.of(), rules());
        assertThat(report.breakdown().hardScore()).isPositive();
    }

    @Test
    void excludesEmployeeWithoutRequiredSkill() {
        Employee e1 = new Employee("E001", "张三", Set.of("主管"), Set.of(), Set.of(), "");

        List<ShiftSlot> solved = strategy.solve(List.of(slot(0L, MONDAY)), List.of(e1), List.of(), rules());

        assertThat(solved.get(0).getEmployee()).isNull();
    }

    @Test
    void excludesEmployeeOnLeave() {
        Employee e1 = new Employee("E001", "张三", Set.of("收银"), Set.of(), Set.of(), "");
        Leave leave = new Leave("E001", MONDAY, MONDAY);

        List<ShiftSlot> solved = strategy.solve(List.of(slot(0L, MONDAY)), List.of(e1), List.of(leave), rules());

        assertThat(solved.get(0).getEmployee()).isNull();
    }

    @Test
    void respectsMaxDailyHours() {
        Employee e1 = new Employee("E001", "张三", Set.of("收银"), Set.of(), Set.of(), "");
        Shift evening = new Shift("evening", "晚班",
                LocalTime.of(16, 0), LocalTime.of(23, 0), false, Map.of("收银", 1));
        ShiftSlot s1 = slot(0L, MONDAY);
        ShiftSlot s2 = new ShiftSlot(1L, MONDAY, evening, "收银",
                LocalDateTime.of(MONDAY, LocalTime.of(16, 0)),
                LocalDateTime.of(MONDAY, LocalTime.of(23, 0)));

        List<ShiftSlot> solved = strategy.solve(List.of(s1, s2), List.of(e1), List.of(), rules());

        long assigned = solved.stream().filter(s -> s.getEmployee() != null).count();
        assertThat(assigned).isLessThanOrEqualTo(1);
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
