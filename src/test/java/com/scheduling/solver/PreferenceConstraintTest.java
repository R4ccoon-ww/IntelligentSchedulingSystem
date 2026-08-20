package com.scheduling.solver;

import ai.timefold.solver.test.api.score.stream.ConstraintVerifier;
import com.scheduling.domain.Employee;
import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.Set;

class PreferenceConstraintTest {

    private final LocalDate monday = LocalDate.of(2026, 8, 24);
    private final LocalDate sunday = LocalDate.of(2026, 8, 30);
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
    void matchingPreferredShiftTypeRewards() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of("早班"), Set.of(), "");
        ShiftSlot slot = slotOn(monday, alice);

        verifier.verifyThat(SchedulingConstraintProvider::s1PreferredShiftType)
                .given(slot)
                .rewardsWith(1);
    }

    @Test
    void nonMatchingShiftTypeHasNoImpact() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of("晚班"), Set.of(), "");
        ShiftSlot slot = slotOn(monday, alice);

        verifier.verifyThat(SchedulingConstraintProvider::s1PreferredShiftType)
                .given(slot)
                .hasNoImpact();
    }

    @Test
    void freePreferredRestDayRewards() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(DayOfWeek.SUNDAY), "");
        ShiftSlot mondaySlot = slotOn(monday, alice);

        verifier.verifyThat(SchedulingConstraintProvider::s2PreferredRestDay)
                .given(alice, mondaySlot)
                .rewardsWith(1);
    }

    @Test
    void workedPreferredRestDayHasNoImpact() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(DayOfWeek.SUNDAY), "");
        ShiftSlot sundaySlot = slotOn(sunday, alice);

        verifier.verifyThat(SchedulingConstraintProvider::s2PreferredRestDay)
                .given(alice, sundaySlot)
                .hasNoImpact();
    }
}
