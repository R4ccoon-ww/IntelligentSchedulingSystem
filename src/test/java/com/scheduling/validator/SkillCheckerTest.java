package com.scheduling.validator;

import com.scheduling.domain.Employee;
import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SkillCheckerTest {

    private final LocalDate date = LocalDate.of(2026, 8, 24);
    private final Shift shift = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));

    private ShiftSlot slot(long id, String skill, Employee employee) {
        ShiftSlot slot = new ShiftSlot(id, date, shift, skill,
                LocalDateTime.of(2026, 8, 24, 8, 0), LocalDateTime.of(2026, 8, 24, 16, 0));
        slot.setEmployee(employee);
        return slot;
    }

    @Test
    void wrongSkillReportsH2Violation() {
        Employee bob = new Employee("E001", "Bob", Set.of("收银"), Set.of(), Set.of(), "");
        SkillChecker checker = new SkillChecker();

        List<Violation> violations = checker.check(List.of(slot(1L, "主管", bob)));

        assertThat(violations).hasSize(1);
        Violation v = violations.get(0);
        assertThat(v.constraintId()).isEqualTo("H2");
        assertThat(v.constraintName()).isEqualTo("技能覆盖");
        assertThat(v.toLine()).contains("E001");
        assertThat(v.toLine()).contains("主管");
    }

    @Test
    void matchingSkillReportsNoViolation() {
        Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        SkillChecker checker = new SkillChecker();

        assertThat(checker.check(List.of(slot(1L, "收银", alice)))).isEmpty();
    }

    @Test
    void unassignedSlotHasNoSkillViolation() {
        SkillChecker checker = new SkillChecker();

        assertThat(checker.check(List.of(slot(1L, "收银", null)))).isEmpty();
    }
}
