package com.scheduling.validator;

import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ValidatorServiceTest {

    private final LocalDate monday = LocalDate.of(2026, 8, 24);
    private final LocalDate tuesday = LocalDate.of(2026, 8, 25);

    private final Shift morning = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, Map.of("收银", 1, "主管", 1));
    private final Shift night = new Shift("night", "夜班",
            LocalTime.of(22, 0), LocalTime.of(6, 0), true, Map.of("收银", 1));

    private final Employee alice = new Employee("E001", "Alice", Set.of("收银"), Set.of("夜班"),
            Set.of(java.time.DayOfWeek.SUNDAY), "");
    private final Employee bob = new Employee("E002", "Bob", Set.of("收银"), Set.of(), Set.of(), "");
    private final Employee carol = new Employee("E003", "Carol", Set.of("收银"), Set.of(), Set.of(), "");

    private final LaborRules rules = new LaborRules(8, 40, 6, 11, 1);

    private ShiftSlot slot(long id, LocalDate date, Shift shift, String skill,
                           LocalDateTime start, LocalDateTime end, Employee employee) {
        ShiftSlot slot = new ShiftSlot(id, date, shift, skill, start, end);
        slot.setEmployee(employee);
        return slot;
    }

    private List<ShiftSlot> buildSlots() {
        return List.of(
                // H1 未指派
                slot(1L, monday, morning, "收银",
                        LocalDateTime.of(monday, LocalTime.of(8, 0)),
                        LocalDateTime.of(monday, LocalTime.of(16, 0)), null),
                // H2 技能不符（bob 无 主管 技能）
                slot(2L, monday, morning, "主管",
                        LocalDateTime.of(monday, LocalTime.of(8, 0)),
                        LocalDateTime.of(monday, LocalTime.of(16, 0)), bob),
                // H3 跨午夜重叠（alice）
                slot(3L, monday, night, "收银",
                        LocalDateTime.of(monday, LocalTime.of(22, 0)),
                        LocalDateTime.of(tuesday, LocalTime.of(6, 0)), alice),
                slot(4L, tuesday, night, "收银",
                        LocalDateTime.of(tuesday, LocalTime.of(4, 0)),
                        LocalDateTime.of(tuesday, LocalTime.of(12, 0)), alice),
                // H4 请假（carol 8/25 请假）
                slot(5L, tuesday, morning, "收银",
                        LocalDateTime.of(tuesday, LocalTime.of(8, 0)),
                        LocalDateTime.of(tuesday, LocalTime.of(16, 0)), carol),
                // H5 每日工时超限（carol 10h > 8h）
                slot(6L, monday, morning, "收银",
                        LocalDateTime.of(monday, LocalTime.of(8, 0)),
                        LocalDateTime.of(monday, LocalTime.of(18, 0)), carol));
    }

    @Test
    void validateReportsAllHardViolationsAndScore() {
        ValidatorService service = new ValidatorService();

        ValidationReport report = service.validate(buildSlots(),
                List.of(alice, bob, carol),
                List.of(new Leave("E003", tuesday, tuesday)),
                rules);

        assertThat(report.violations()).hasSize(5);
        assertThat(report.breakdown().perConstraint())
                .containsEntry("H1", 1)
                .containsEntry("H2", 1)
                .containsEntry("H3", 1)
                .containsEntry("H4", 1)
                .containsEntry("H5", 1)
                .containsEntry("S1", 2)
                .containsEntry("S2", 1)
                .containsEntry("S3", 12);
        assertThat(report.breakdown().hardScore()).isEqualTo(111110);
        assertThat(report.breakdown().softScore()).isEqualTo(-9);
    }

    @Test
    void validateOfLegalScheduleReportsNoHardViolations() {
        ValidatorService service = new ValidatorService();
        List<ShiftSlot> slots = List.of(
                slot(1L, monday, morning, "收银",
                        LocalDateTime.of(monday, LocalTime.of(8, 0)),
                        LocalDateTime.of(monday, LocalTime.of(16, 0)), alice),
                slot(2L, monday, morning, "收银",
                        LocalDateTime.of(monday, LocalTime.of(8, 0)),
                        LocalDateTime.of(monday, LocalTime.of(16, 0)), bob));

        ValidationReport report = service.validate(slots, List.of(alice, bob), List.of(), rules);

        assertThat(report.violations()).isEmpty();
        assertThat(report.breakdown().hardScore()).isZero();
    }

    @Test
    void writerRendersViolationLinesAndScoreText(@TempDir Path tempDir) throws Exception {
        ValidatorService service = new ValidatorService();
        ValidationReport report = service.validate(buildSlots(),
                List.of(alice, bob, carol),
                List.of(new Leave("E003", tuesday, tuesday)),
                rules);

        ViolationWriter writer = new ViolationWriter();
        String text = writer.render(report);

        assertThat(text).contains("[硬] H1 人数 | 2026-08-24 早班 收银 → (未指派)");
        assertThat(text).contains("[硬] H2 技能覆盖 |");
        assertThat(text).contains("主管");
        assertThat(text).contains("[硬] H3 不重叠 |");
        assertThat(text).contains("与另一槽位时间重叠");
        assertThat(text).contains("[硬] H4 请假 |");
        assertThat(text).contains("[硬] H5 劳动规则 |");
        assertThat(text).contains("每日工时");
        assertThat(text).contains("硬分 = 1×100 + 1×1000 + 1×100000 + 1×10000 + 1×10 = 111110");
        assertThat(text).contains("软分 = 2 + 1 - 12 = -9");

        Path target = tempDir.resolve("violations.txt");
        writer.write(report, target);

        assertThat(Files.readString(target)).isEqualTo(text);
    }
}
