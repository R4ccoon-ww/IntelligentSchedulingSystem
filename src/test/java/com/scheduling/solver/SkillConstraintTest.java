package com.scheduling.solver;

import ai.timefold.solver.test.api.score.stream.ConstraintVerifier;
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

class SkillConstraintTest {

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

    private ShiftSlot slotFor(String skill, Employee employee) {
        ShiftSlot slot = new ShiftSlot(nextId++, date, shift, skill,
                LocalDateTime.of(2026, 8, 24, 8, 0), LocalDateTime.of(2026, 8, 24, 16, 0));
        slot.setEmployee(employee);
        return slot;
    }

    @Test
    void wrongSkillPenalizesHard() {
        Employee bob = new Employee("e1", "Bob", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot slot = slotFor("主管", bob);

        verifier.verifyThat(SchedulingConstraintProvider::h2Skill)
                .given(slot)
                .penalizesBy(1000);
    }

    @Test
    void matchingSkillIsSatisfied() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot slot = slotFor("收银", alice);

        verifier.verifyThat(SchedulingConstraintProvider::h2Skill)
                .given(slot)
                .hasNoImpact();
    }

    @Test
    void unassignedSlotHasNoSkillViolation() {
        ShiftSlot slot = new ShiftSlot(nextId++, date, shift, "收银",
                LocalDateTime.of(2026, 8, 24, 8, 0), LocalDateTime.of(2026, 8, 24, 16, 0));

        verifier.verifyThat(SchedulingConstraintProvider::h2Skill)
                .given(slot)
                .hasNoImpact();
    }
}
