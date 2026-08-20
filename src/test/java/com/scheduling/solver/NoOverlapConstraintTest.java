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

class NoOverlapConstraintTest {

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

    private ShiftSlot slot(LocalDateTime start, LocalDateTime end, Employee employee) {
        ShiftSlot slot = new ShiftSlot(nextId++, date, shift, "收银", start, end);
        slot.setEmployee(employee);
        return slot;
    }

    @Test
    void sameEmployeeOverlappingSlotsPenalizeHard() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot morning = slot(LocalDateTime.of(2026, 8, 24, 8, 0),
                LocalDateTime.of(2026, 8, 24, 16, 0), alice);
        ShiftSlot midday = slot(LocalDateTime.of(2026, 8, 24, 12, 0),
                LocalDateTime.of(2026, 8, 24, 20, 0), alice);

        verifier.verifyThat(SchedulingConstraintProvider::h3NoOverlap)
                .given(morning, midday)
                .penalizesBy(100000);
    }

    @Test
    void adjacentSlotsDoNotOverlap() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot morning = slot(LocalDateTime.of(2026, 8, 24, 8, 0),
                LocalDateTime.of(2026, 8, 24, 16, 0), alice);
        ShiftSlot evening = slot(LocalDateTime.of(2026, 8, 24, 16, 0),
                LocalDateTime.of(2026, 8, 25, 0, 0), alice);

        verifier.verifyThat(SchedulingConstraintProvider::h3NoOverlap)
                .given(morning, evening)
                .hasNoImpact();
    }

    @Test
    void differentEmployeesMayOverlap() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        Employee bob = new Employee("e2", "Bob", Set.of("收银"), Set.of(), Set.of(), "");
        ShiftSlot a = slot(LocalDateTime.of(2026, 8, 24, 8, 0),
                LocalDateTime.of(2026, 8, 24, 16, 0), alice);
        ShiftSlot b = slot(LocalDateTime.of(2026, 8, 24, 12, 0),
                LocalDateTime.of(2026, 8, 24, 20, 0), bob);

        verifier.verifyThat(SchedulingConstraintProvider::h3NoOverlap)
                .given(a, b)
                .hasNoImpact();
    }

    @Test
    void crossMidnightOverlapPenalizesHard() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        // 夜班：22:00 -> 次日 06:00
        ShiftSlot night = slot(LocalDateTime.of(2026, 8, 24, 22, 0),
                LocalDateTime.of(2026, 8, 25, 6, 0), alice);
        // 次日早班：04:00 -> 12:00，与夜班在 04:00-06:00 重叠
        ShiftSlot early = slot(LocalDateTime.of(2026, 8, 25, 4, 0),
                LocalDateTime.of(2026, 8, 25, 12, 0), alice);

        verifier.verifyThat(SchedulingConstraintProvider::h3NoOverlap)
                .given(night, early)
                .penalizesBy(100000);
    }

    @Test
    void identicalSlotsForSameEmployeePenalizeHard() {
        Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        // 需求人数 > 1 时，同一 (日期, 班次, 技能) 产生起止完全相同的两个槽位，
        // 仅靠 id 区分；二者仍构成同一员工的重叠指派。
        ShiftSlot a = slot(LocalDateTime.of(2026, 8, 24, 8, 0),
                LocalDateTime.of(2026, 8, 24, 16, 0), alice);
        ShiftSlot b = slot(LocalDateTime.of(2026, 8, 24, 8, 0),
                LocalDateTime.of(2026, 8, 24, 16, 0), alice);

        verifier.verifyThat(SchedulingConstraintProvider::h3NoOverlap)
                .given(a, b)
                .penalizesBy(100000);
    }
}
