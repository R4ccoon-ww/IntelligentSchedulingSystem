package com.scheduling.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

class ScheduleWriterTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 8, 24);

    private final ScheduleWriter writer = new ScheduleWriter();
    private final ObjectMapper mapper = new ObjectMapper();

    private final Shift morning = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1));

    @Test
    void rendersShapeAndSortsAssignments() throws Exception {
        Employee e1 = new Employee("E001", "张三", Set.of("收银"), Set.of(), Set.of(), "");
        Employee e2 = new Employee("E002", "李四", Set.of("收银"), Set.of(), Set.of(), "");

        // 乱序输入：日期倒序、员工倒序，验证输出按 (date, shiftId, skill, employeeId) 排序。
        ShiftSlot tuesday = slot(0L, MONDAY.plusDays(1), e2);
        ShiftSlot mondayB = slot(1L, MONDAY, e2);
        ShiftSlot mondayA = slot(2L, MONDAY, e1);
        ShiftSlot unassigned = slot(3L, MONDAY, null);

        String json = writer.render(MONDAY, List.of(tuesday, mondayB, mondayA, unassigned));
        JsonNode root = mapper.readTree(json);

        assertThat(root.get("weekStart").asText()).isEqualTo("2026-08-24");

        JsonNode assignments = root.get("assignments");
        assertThat(assignments).hasSize(3); // 未指派槽位被排除

        assertThat(assignments.get(0).get("date").asText()).isEqualTo("2026-08-24");
        assertThat(assignments.get(0).get("employeeId").asText()).isEqualTo("E001");
        assertThat(assignments.get(0).get("shiftId").asText()).isEqualTo("morning");
        assertThat(assignments.get(0).get("shiftName").asText()).isEqualTo("早班");
        assertThat(assignments.get(0).get("start").asText()).isEqualTo("08:00");
        assertThat(assignments.get(0).get("end").asText()).isEqualTo("16:00");
        assertThat(assignments.get(0).get("skill").asText()).isEqualTo("收银");
        assertThat(assignments.get(0).get("employeeName").asText()).isEqualTo("张三");

        assertThat(assignments.get(1).get("date").asText()).isEqualTo("2026-08-24");
        assertThat(assignments.get(1).get("employeeId").asText()).isEqualTo("E002");

        assertThat(assignments.get(2).get("date").asText()).isEqualTo("2026-08-25");
        assertThat(assignments.get(2).get("employeeId").asText()).isEqualTo("E002");
    }

    private ShiftSlot slot(long id, LocalDate date, Employee employee) {
        ShiftSlot slot = new ShiftSlot(id, date, morning, "收银",
                LocalDateTime.of(date, LocalTime.of(8, 0)),
                LocalDateTime.of(date, LocalTime.of(16, 0)));
        slot.setEmployee(employee);
        return slot;
    }
}
