package com.scheduling.validator;

import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class LaborRuleCheckerTest {

    private final LocalDate monday = LocalDate.of(2026, 8, 24);
    private final Shift shift = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));
    private final LaborRules rules = new LaborRules(8, 40, 6, 11, 1);
    private final Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(), "");

    private long nextId = 0L;

    private ShiftSlot slotOn(LocalDate day, int startHour, int endHour) {
        ShiftSlot slot = new ShiftSlot(nextId++, day, shift, "收银",
                LocalDateTime.of(day, LocalTime.of(startHour, 0)),
                LocalDateTime.of(day, LocalTime.of(endHour, 0)));
        slot.setEmployee(alice);
        return slot;
    }

    private List<ShiftSlot> dailySlots(int startHour, int endHour, int count) {
        List<ShiftSlot> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(slotOn(monday.plusDays(i), startHour, endHour));
        }
        return list;
    }

    private LaborRuleChecker checker() {
        return new LaborRuleChecker();
    }

    @Test
    void dailyHoursExceedingMaxReportsH5() {
        List<Violation> violations = checker().checkDailyHours(List.of(slotOn(monday, 8, 18)), rules);
        assertThat(violations).hasSize(1);
        assertThat(violations.get(0).constraintId()).isEqualTo("H5");
        assertThat(violations.get(0).toLine()).contains("每日工时");
    }

    @Test
    void dailyHoursWithinMaxReportsNothing() {
        assertThat(checker().checkDailyHours(List.of(slotOn(monday, 8, 16)), rules)).isEmpty();
    }

    @Test
    void weeklyHoursExceedingMaxReportsH5() {
        // 5 天 × 9h = 45h > 40h
        List<Violation> violations = checker().checkWeeklyHours(dailySlots(8, 17, 5), rules);
        assertThat(violations).hasSize(1);
        assertThat(violations.get(0).toLine()).contains("每周工时");
    }

    @Test
    void weeklyHoursWithinMaxReportsNothing() {
        // 5 天 × 8h = 40h
        assertThat(checker().checkWeeklyHours(dailySlots(8, 16, 5), rules)).isEmpty();
    }

    @Test
    void consecutiveDaysExceedingMaxReportsH5() {
        // 7 连续天 > 6
        List<Violation> violations = checker().checkConsecutiveDays(dailySlots(8, 16, 7), rules);
        assertThat(violations).hasSize(1);
        assertThat(violations.get(0).toLine()).contains("连续工作");
    }

    @Test
    void consecutiveDaysWithinMaxReportsNothing() {
        assertThat(checker().checkConsecutiveDays(dailySlots(8, 16, 6), rules)).isEmpty();
    }

    @Test
    void insufficientRestBetweenShiftsReportsH5() {
        ShiftSlot first = slotOn(monday, 8, 16);
        ShiftSlot second = new ShiftSlot(nextId++, monday, shift, "收银",
                LocalDateTime.of(monday, LocalTime.of(23, 0)),
                LocalDateTime.of(monday.plusDays(1), LocalTime.of(7, 0)));
        second.setEmployee(alice);

        List<Violation> violations = checker().checkRestBetweenShifts(List.of(first, second), rules);
        assertThat(violations).hasSize(1);
        assertThat(violations.get(0).toLine()).contains("班间休息");
    }

    @Test
    void sufficientRestBetweenShiftsReportsNothing() {
        ShiftSlot first = slotOn(monday, 8, 16);
        ShiftSlot second = slotOn(monday.plusDays(1), 8, 16);

        assertThat(checker().checkRestBetweenShifts(List.of(first, second), rules)).isEmpty();
    }

    @Test
    void tooFewRestDaysPerWeekReportsH5() {
        // 工作 7 天，休息 0 天 < 1
        List<Violation> violations = checker().checkRestDaysPerWeek(dailySlots(8, 16, 7), rules);
        assertThat(violations).hasSize(1);
        assertThat(violations.get(0).toLine()).contains("每周休息");
    }

    @Test
    void sufficientRestDaysPerWeekReportsNothing() {
        // 工作 6 天，休息 1 天
        assertThat(checker().checkRestDaysPerWeek(dailySlots(8, 16, 6), rules)).isEmpty();
    }

    @Test
    void combinedCheckAggregatesAllSubRules() {
        // 单个 10h 槽位：仅触发每日工时子规则
        List<Violation> violations = checker().check(List.of(slotOn(monday, 8, 18)), rules);
        assertThat(violations).hasSize(1);
        assertThat(violations.get(0).constraintName()).isEqualTo("劳动规则");
    }
}
