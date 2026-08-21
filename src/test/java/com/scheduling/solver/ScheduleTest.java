package com.scheduling.solver;

import ai.timefold.solver.core.api.score.buildin.hardsoft.HardSoftScore;
import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.ShiftSlot;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduleTest {

    @Test
    void gettersSettersRoundTrip() {
        Schedule schedule = new Schedule();
        LocalDate weekStart = LocalDate.of(2026, 8, 24);
        List<ShiftSlot> slots = List.of();
        List<Employee> employees = List.of();
        List<Leave> leaves = List.of();
        LaborRules rules = new LaborRules(8, 40, 6, 11, 1);
        HardSoftScore score = HardSoftScore.ONE_HARD;

        schedule.setWeekStart(weekStart);
        schedule.setSlots(slots);
        schedule.setEmployees(employees);
        schedule.setLeaves(leaves);
        schedule.setRules(rules);
        schedule.setScore(score);

        assertThat(schedule.getWeekStart()).isEqualTo(weekStart);
        assertThat(schedule.getSlots()).isSameAs(slots);
        assertThat(schedule.getEmployees()).isSameAs(employees);
        assertThat(schedule.getLeaves()).isSameAs(leaves);
        assertThat(schedule.getRules()).isSameAs(rules);
        assertThat(schedule.getScore()).isSameAs(score);
    }
}
