package com.scheduling.io;

import com.scheduling.domain.Employee;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EmployeeParserTest {

    private final EmployeeParser parser = new EmployeeParser();

    @Test
    void parsesEmployeesJson() throws IOException {
        Path file = Path.of("src/test/resources/employees.json");

        List<Employee> employees = parser.parse(file);

        assertThat(employees).hasSize(3);

        Employee first = employees.get(0);
        assertThat(first.id()).isEqualTo("E001");
        assertThat(first.name()).isEqualTo("张三");
        assertThat(first.skills()).containsExactlyInAnyOrder("收银", "主管");
        assertThat(first.preferredShiftTypes()).containsExactlyInAnyOrder("早班");
        assertThat(first.preferredRestDays()).containsExactlyInAnyOrder(DayOfWeek.MONDAY);
        assertThat(first.notes()).isEmpty();

        Employee second = employees.get(1);
        assertThat(second.id()).isEqualTo("E002");
        assertThat(second.name()).isEqualTo("李四");
        assertThat(second.skills()).containsExactlyInAnyOrder("收银");
        assertThat(second.preferredShiftTypes()).containsExactlyInAnyOrder("早班", "晚班");
        assertThat(second.preferredRestDays()).containsExactlyInAnyOrder(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
        assertThat(second.notes()).isEqualTo("新员工");

        Employee third = employees.get(2);
        assertThat(third.id()).isEqualTo("E003");
        assertThat(third.name()).isEqualTo("王五");
        assertThat(third.skills()).isEmpty();
        assertThat(third.preferredShiftTypes()).isEmpty();
        assertThat(third.preferredRestDays()).isEmpty();
        assertThat(third.notes()).isEmpty();
    }
}
