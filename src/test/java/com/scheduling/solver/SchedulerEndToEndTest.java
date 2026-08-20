package com.scheduling.solver;

import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SchedulerEndToEndTest {

    private final LocalDate monday = LocalDate.of(2026, 8, 24);
    private final Shift shift = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));

    private SchedulerService service;

    @BeforeEach
    void setUp() {
        service = new SchedulerService();
    }

    private Schedule feasibleProblem() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        Employee bob = new Employee("e2", "Bob", Set.of("收银"), Set.of(), Set.of(), "");

        ShiftSlot slot1 = new ShiftSlot(0L, monday, shift, "收银",
                LocalDateTime.of(2026, 8, 24, 8, 0), LocalDateTime.of(2026, 8, 24, 16, 0));
        ShiftSlot slot2 = new ShiftSlot(1L, monday.plusDays(1), shift, "收银",
                LocalDateTime.of(2026, 8, 25, 8, 0), LocalDateTime.of(2026, 8, 25, 16, 0));

        return new Schedule(monday, List.of(slot1, slot2), List.of(alice, bob),
                List.<Leave>of(), new LaborRules(8, 40, 6, 11, 1));
    }

    private List<String> assignmentIds(Schedule schedule) {
        return schedule.getSlots().stream()
                .map(slot -> slot.getEmployee() == null ? null : slot.getEmployee().id())
                .toList();
    }

    @Test
    void feasibleProblemYieldsHardScoreZero() {
        Schedule solution = service.solve(feasibleProblem());

        assertThat(solution.getScore()).isNotNull();
        assertThat(solution.getScore().hardScore()).isZero();
        assertThat(solution.getSlots()).allMatch(slot -> slot.getEmployee() != null);
    }

    @Test
    void sameInputTwiceYieldsIdenticalResult() {
        Schedule first = service.solve(feasibleProblem());
        Schedule second = service.solve(feasibleProblem());

        assertThat(assignmentIds(first)).isEqualTo(assignmentIds(second));
        assertThat(first.getScore()).isEqualTo(second.getScore());
    }

    @Test
    void optimizesSoftPreferencesInsteadOfStoppingAtFirstFeasibleSolution() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of("早班"), Set.of(), "");
        Employee bob = new Employee("e2", "Bob", Set.of("收银"), Set.of(), Set.of(), "");
        Employee carol = new Employee("e3", "Carol", Set.of("收银"), Set.of("早班"), Set.of(), "");

        ShiftSlot slot = new ShiftSlot(0L, monday, shift, "收银",
                LocalDateTime.of(2026, 8, 24, 8, 0), LocalDateTime.of(2026, 8, 24, 16, 0));

        Schedule solution = service.solve(new Schedule(monday, List.of(slot), List.of(alice, bob, carol),
                List.<Leave>of(), new LaborRules(8, 40, 6, 11, 1)));

        assertThat(solution.getScore()).isNotNull();
        assertThat(solution.getScore().hardScore()).isZero();
        // Bob has no shift-type preference; Alice and Carol do. A solver that stops at the first
        // hard-feasible solution could leave the slot on Bob (soft 0), but the optimizing
        // termination must reward the satisfied S1 preference (soft 1).
        assertThat(solution.getScore().softScore()).isEqualTo(1);
    }
}
