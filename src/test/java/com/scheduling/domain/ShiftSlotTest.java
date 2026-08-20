package com.scheduling.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ShiftSlotTest {

    private final Shift shift = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 2));
    private final LocalDate date = LocalDate.of(2026, 8, 24);
    private final LocalDateTime start = LocalDateTime.of(2026, 8, 24, 8, 0);
    private final LocalDateTime end = LocalDateTime.of(2026, 8, 24, 16, 0);

    @Test
    void sameIdIsEqualRegardlessOfEmployeeAndBusinessFields() {
        ShiftSlot a = new ShiftSlot(1L, date, shift, "收银", start, end);
        ShiftSlot b = new ShiftSlot(1L, date, shift, "主管", start.plusHours(1), end.plusHours(1));
        b.setEmployee(new Employee("e1", "Alice", Set.of("收银"), Set.of(), Set.of(), ""));

        assertThat(a.getEmployee()).isNull();
        assertThat(b.getEmployee()).isNotNull();
        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void differingIdBreaksEquality() {
        ShiftSlot a = new ShiftSlot(1L, date, shift, "收银", start, end);
        ShiftSlot b = new ShiftSlot(2L, date, shift, "收银", start, end);

        assertThat(a).isNotEqualTo(b);
    }

    @Test
    void toStringIsUseful() {
        ShiftSlot slot = new ShiftSlot(1L, date, shift, "收银", start, end);

        assertThat(slot.toString())
                .contains("morning")
                .contains("收银")
                .contains("2026-08-24");
    }
}
