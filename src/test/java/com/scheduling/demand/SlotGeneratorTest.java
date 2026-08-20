package com.scheduling.demand;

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

class SlotGeneratorTest {

    private final SlotGenerator generator = new SlotGenerator();

    @Test
    void generatesRequestedNumberOfSlotsWithCorrectFields() {
        Shift shift = new Shift("morning", "早班", LocalTime.of(8, 0), LocalTime.of(16, 0),
                false, Map.of("收银", 2));
        LocalDate date = LocalDate.of(2026, 8, 24);

        List<ShiftSlot> slots = generator.generate(date, shift, "收银", 3);

        assertThat(slots).hasSize(3);
        for (ShiftSlot slot : slots) {
            assertThat(slot.getDate()).isEqualTo(date);
            assertThat(slot.getShift()).isSameAs(shift);
            assertThat(slot.getSkill()).isEqualTo("收银");
            assertThat(slot.getStartAt()).isEqualTo(LocalDateTime.of(2026, 8, 24, 8, 0));
            assertThat(slot.getEndAt()).isEqualTo(LocalDateTime.of(2026, 8, 24, 16, 0));
            assertThat(slot.getEmployee()).isNull();
        }
    }

    @Test
    void crossMidnightShiftEndsOnNextDay() {
        Shift shift = new Shift("night", "夜班", LocalTime.of(22, 0), LocalTime.of(6, 0),
                true, Map.of("收银", 1));
        LocalDate date = LocalDate.of(2026, 8, 24);

        List<ShiftSlot> slots = generator.generate(date, shift, "收银", 1);

        assertThat(slots).hasSize(1);
        ShiftSlot slot = slots.get(0);
        assertThat(slot.getStartAt()).isEqualTo(LocalDateTime.of(2026, 8, 24, 22, 0));
        assertThat(slot.getEndAt()).isEqualTo(LocalDateTime.of(2026, 8, 25, 6, 0));
    }

    @Test
    void employeeIsMutableAndDefaultsToNull() {
        Shift shift = new Shift("morning", "早班", LocalTime.of(8, 0), LocalTime.of(16, 0),
                false, Map.of("收银", 2));
        ShiftSlot slot = generator.generate(LocalDate.of(2026, 8, 24), shift, "收银", 1).get(0);

        assertThat(slot.getEmployee()).isNull();

        Employee employee = new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), "");
        slot.setEmployee(employee);

        assertThat(slot.getEmployee()).isSameAs(employee);
    }
}
