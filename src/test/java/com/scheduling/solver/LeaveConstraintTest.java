package com.scheduling.solver;

import ai.timefold.solver.test.api.score.stream.ConstraintVerifier;
import com.scheduling.domain.Employee;
import com.scheduling.domain.Leave;
import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.Set;

class LeaveConstraintTest {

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

    private ShiftSlot slotOn(LocalDate day, Employee employee) {
        ShiftSlot slot = new ShiftSlot(nextId++, day, shift, "收银",
                LocalDateTime.of(day, LocalTime.of(8, 0)), LocalDateTime.of(day, LocalTime.of(16, 0)));
        slot.setEmployee(employee);
        return slot;
    }

    @Test
    void leaveCoveringSlotDatePenalizesHard() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot slot = slotOn(date, alice);
        Leave leave = new Leave("e1", date, date);

        verifier.verifyThat(SchedulingConstraintProvider::h4Leave)
                .given(slot, leave)
                .penalizesBy(10000);
    }

    @Test
    void crossDayLeaveCoveringSlotDatePenalizesHard() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot slot = slotOn(date.plusDays(1), alice);
        Leave leave = new Leave("e1", date, date.plusDays(2));

        verifier.verifyThat(SchedulingConstraintProvider::h4Leave)
                .given(slot, leave)
                .penalizesBy(10000);
    }

    @Test
    void leaveOutsideSlotDateHasNoImpact() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot slot = slotOn(date.plusDays(3), alice);
        Leave leave = new Leave("e1", date, date.plusDays(2));

        verifier.verifyThat(SchedulingConstraintProvider::h4Leave)
                .given(slot, leave)
                .hasNoImpact();
    }

    @Test
    void leaveOfDifferentEmployeeHasNoImpact() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot slot = slotOn(date, alice);
        Leave leave = new Leave("e2", date, date);

        verifier.verifyThat(SchedulingConstraintProvider::h4Leave)
                .given(slot, leave)
                .hasNoImpact();
    }
}
