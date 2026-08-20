package com.scheduling.solver;

import ai.timefold.solver.test.api.score.stream.ConstraintVerifier;
import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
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
import java.util.stream.Stream;

class LaborRuleConstraintTest {

    private final LocalDate monday = LocalDate.of(2026, 8, 24);
    private final Shift shift = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));
    private final LaborRules rules = new LaborRules(8, 40, 6, 11, 1);
    private final Employee alice = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");

    private long nextId = 0L;

    private ConstraintVerifier<SchedulingConstraintProvider, Schedule> verifier;

    @BeforeEach
    void setUp() {
        verifier = ConstraintVerifier.build(new SchedulingConstraintProvider(),
                Schedule.class, ShiftSlot.class);
    }

    private ShiftSlot slotOn(LocalDate day, int startHour, int endHour) {
        ShiftSlot slot = new ShiftSlot(nextId++, day, shift, "收银",
                LocalDateTime.of(day, LocalTime.of(startHour, 0)),
                LocalDateTime.of(day, LocalTime.of(endHour, 0)));
        slot.setEmployee(alice);
        return slot;
    }

    private List<ShiftSlot> dailySlots(int startHour, int endHour, int count) {
        return Stream.iterate(0, i -> i + 1)
                .limit(count)
                .map(i -> slotOn(monday.plusDays(i), startHour, endHour))
                .toList();
    }

    @Test
    void dailyHoursExceedingMaxPenalizesHard() {
        ShiftSlot slot = slotOn(monday, 8, 18);

        verifier.verifyThat(SchedulingConstraintProvider::h5DailyHours)
                .given(slot, rules)
                .penalizesBy(10);
    }

    @Test
    void dailyHoursWithinMaxHasNoImpact() {
        ShiftSlot slot = slotOn(monday, 8, 16);

        verifier.verifyThat(SchedulingConstraintProvider::h5DailyHours)
                .given(slot, rules)
                .hasNoImpact();
    }

    @Test
    void weeklyHoursExceedingMaxPenalizesHard() {
        List<ShiftSlot> slots = dailySlots(8, 17, 5); // 5 * 9h = 45h > 40h

        verifier.verifyThat(SchedulingConstraintProvider::h5WeeklyHours)
                .given(withRules(slots))
                .penalizesBy(10);
    }

    @Test
    void weeklyHoursWithinMaxHasNoImpact() {
        List<ShiftSlot> slots = dailySlots(8, 16, 5); // 5 * 8h = 40h

        verifier.verifyThat(SchedulingConstraintProvider::h5WeeklyHours)
                .given(withRules(slots))
                .hasNoImpact();
    }

    @Test
    void consecutiveDaysExceedingMaxPenalizesHard() {
        List<ShiftSlot> slots = dailySlots(8, 16, 7); // 7 连续天 > 6

        verifier.verifyThat(SchedulingConstraintProvider::h5ConsecutiveDays)
                .given(withRules(slots))
                .penalizesBy(10);
    }

    @Test
    void consecutiveDaysWithinMaxHasNoImpact() {
        List<ShiftSlot> slots = dailySlots(8, 16, 6); // 6 连续天

        verifier.verifyThat(SchedulingConstraintProvider::h5ConsecutiveDays)
                .given(withRules(slots))
                .hasNoImpact();
    }

    @Test
    void insufficientRestBetweenShiftsPenalizesHard() {
        ShiftSlot first = slotOn(monday, 8, 16);
        ShiftSlot second = new ShiftSlot(nextId++, monday, shift, "收银",
                LocalDateTime.of(monday, LocalTime.of(23, 0)),
                LocalDateTime.of(monday.plusDays(1), LocalTime.of(7, 0)));
        second.setEmployee(alice);

        verifier.verifyThat(SchedulingConstraintProvider::h5RestBetweenShifts)
                .given(first, second, rules)
                .penalizesBy(10);
    }

    @Test
    void sufficientRestBetweenShiftsHasNoImpact() {
        ShiftSlot first = slotOn(monday, 8, 16);
        ShiftSlot second = slotOn(monday.plusDays(1), 8, 16);

        verifier.verifyThat(SchedulingConstraintProvider::h5RestBetweenShifts)
                .given(first, second, rules)
                .hasNoImpact();
    }

    @Test
    void tooFewRestDaysPerWeekPenalizesHard() {
        List<ShiftSlot> slots = dailySlots(8, 16, 7); // 工作 7 天，休息 0 天 < 1

        verifier.verifyThat(SchedulingConstraintProvider::h5RestDaysPerWeek)
                .given(withRules(slots))
                .penalizesBy(10);
    }

    @Test
    void sufficientRestDaysPerWeekHasNoImpact() {
        List<ShiftSlot> slots = dailySlots(8, 16, 6); // 工作 6 天，休息 1 天

        verifier.verifyThat(SchedulingConstraintProvider::h5RestDaysPerWeek)
                .given(withRules(slots))
                .hasNoImpact();
    }

    private Object[] withRules(List<ShiftSlot> slots) {
        Object[] facts = new Object[slots.size() + 1];
        for (int i = 0; i < slots.size(); i++) {
            facts[i] = slots.get(i);
        }
        facts[slots.size()] = rules;
        return facts;
    }
}
