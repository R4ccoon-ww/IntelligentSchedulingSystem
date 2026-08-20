package com.scheduling.solver;

import ai.timefold.solver.core.api.solver.Solver;
import ai.timefold.solver.core.api.solver.SolverFactory;
import ai.timefold.solver.core.config.solver.SolverConfig;
import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduleSolveTest {

    @Test
    void minimalProblemSolves() {
        SolverFactory<Schedule> solverFactory = SolverFactory.create(new SolverConfig()
                .withSolutionClass(Schedule.class)
                .withEntityClasses(ShiftSlot.class)
                .withConstraintProviderClass(SchedulingConstraintProvider.class)
                .withTerminationSpentLimit(Duration.ofSeconds(1)));
        Solver<Schedule> solver = solverFactory.buildSolver();

        LocalDate date = LocalDate.of(2026, 8, 24);
        Shift shift = new Shift("morning", "早班", LocalTime.of(8, 0), LocalTime.of(16, 0),
                false, Map.of("收银", 1));
        ShiftSlot slot = new ShiftSlot(0L, date, shift, "收银",
                LocalDateTime.of(2026, 8, 24, 8, 0), LocalDateTime.of(2026, 8, 24, 16, 0));
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");

        Schedule problem = new Schedule(date, List.of(slot), List.of(alice),
                List.<Leave>of(), new LaborRules(8, 40, 6, 11, 1));

        Schedule solution = solver.solve(problem);

        assertThat(solution).isNotNull();
        assertThat(solution.getScore()).isNotNull();
    }
}
