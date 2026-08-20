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

class FairnessConstraintTest {

    private final LocalDate monday = LocalDate.of(2026, 8, 24);
    private final LocalDate tuesday = LocalDate.of(2026, 8, 25);
    private final Shift shift = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));

    private long nextId = 0L;

    private ConstraintVerifier<SchedulingConstraintProvider, Schedule> verifier;

    @BeforeEach
    void setUp() {
        verifier = ConstraintVerifier.build(new SchedulingConstraintProvider(),
                Schedule.class, ShiftSlot.class);
    }

    private ShiftSlot slotOn(LocalDate day, Employee employee) {
        ShiftSlot slot = new ShiftSlot(nextId++, day, shift, "收银",
                LocalDateTime.of(day, LocalTime.of(8, 0)), LocalDateTime.of(day, LocalTime.of(16, 0)));
        slot.setEmployee(employee);
        return slot;
    }

    @Test
    void unequalWeeklyHoursPenalizeByDeviationFromAverage() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        Employee bob = new Employee("e2", "Bob", Set.of("收银"), Set.of(), Set.of(), "");

        ShiftSlot aliceSlot = slotOn(monday, alice);   // 8h
        ShiftSlot bobSlot1 = slotOn(monday, bob);      // 8h
        ShiftSlot bobSlot2 = slotOn(tuesday, bob);     // 8h -> bob 16h

        // 平均 12h：|8-12| + |16-12| = 4 + 4 = 8
        verifier.verifyThat(SchedulingConstraintProvider::s3Fairness)
                .given(aliceSlot, bobSlot1, bobSlot2)
                .penalizesBy(8);
    }

    @Test
    void equalWeeklyHoursHaveNoImpact() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        Employee bob = new Employee("e2", "Bob", Set.of("收银"), Set.of(), Set.of(), "");

        ShiftSlot aliceSlot = slotOn(monday, alice); // 8h
        ShiftSlot bobSlot = slotOn(monday, bob);     // 8h

        verifier.verifyThat(SchedulingConstraintProvider::s3Fairness)
                .given(aliceSlot, bobSlot)
                .hasNoImpact();
    }
}
