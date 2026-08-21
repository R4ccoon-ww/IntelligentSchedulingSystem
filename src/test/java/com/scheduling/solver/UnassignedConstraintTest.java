package com.scheduling.solver;

import ai.timefold.solver.test.api.score.stream.ConstraintVerifier;
import com.scheduling.config.ConstraintWeights;
import com.scheduling.domain.Employee;
import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class UnassignedConstraintTest {

    private final LocalDate date = LocalDate.of(2026, 8, 24);
    private final Shift shift = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));

    private long nextId = 0L;

    private ConstraintVerifier<SchedulingConstraintProvider, Schedule> verifier;

    @BeforeEach
    void setUp() {
        verifier = ConstraintVerifier.build(new SchedulingConstraintProvider(),
                Schedule.class, ShiftSlot.class);
    }

    private ShiftSlot slot(Employee employee) {
        ShiftSlot slot = new ShiftSlot(nextId++, date, shift, "收银",
                LocalDateTime.of(2026, 8, 24, 8, 0), LocalDateTime.of(2026, 8, 24, 16, 0));
        slot.setEmployee(employee);
        return slot;
    }

    @Test
    void unassignedSlotPenalizesHard() {
        ShiftSlot unassigned = slot(null);

        verifier.verifyThat(SchedulingConstraintProvider::h1Unassigned)
                .given(unassigned)
                .penalizesBy(ConstraintWeights.H1);
    }

    @Test
    void assignedSlotHasNoImpact() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot assigned = slot(alice);

        verifier.verifyThat(SchedulingConstraintProvider::h1Unassigned)
                .given(assigned)
                .hasNoImpact();
    }

    @Test
    void hardWeightsFollowPriorityOrderH3OverH4OverH2OverH1OverH5() {
        assertThat(ConstraintWeights.H3)
                .isGreaterThan(ConstraintWeights.H4);
        assertThat(ConstraintWeights.H4)
                .isGreaterThan(ConstraintWeights.H2);
        assertThat(ConstraintWeights.H2)
                .isGreaterThan(ConstraintWeights.H1);
        assertThat(ConstraintWeights.H1)
                .isGreaterThan(ConstraintWeights.H5);
    }
}
