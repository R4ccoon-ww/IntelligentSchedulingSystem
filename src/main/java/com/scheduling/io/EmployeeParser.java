package com.scheduling.io;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.scheduling.domain.Employee;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 解析 employees.json（JSON 数组）为 {@link Employee} 列表。
 *
 * <p>解析到私有 DTO 后再映射为领域 record，使领域对象与 JSON 结构解耦。
 * 解析失败时抛出异常（fail-fast），由上层处理。</p>
 */
public class EmployeeParser {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Employee> parse(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file)) {
            return parse(reader);
        }
    }

    public List<Employee> parse(Reader reader) throws IOException {
        List<EmployeeDto> dtos = objectMapper.readValue(reader, new TypeReference<>() {
        });
        return dtos.stream().map(this::toEmployee).toList();
    }

    private Employee toEmployee(EmployeeDto dto) {
        return new Employee(
                dto.id(),
                dto.name(),
                toStringSet(dto.skills()),
                toStringSet(dto.preferredShiftTypes()),
                toDayOfWeekSet(dto.preferredRestDays()),
                dto.notes() == null ? "" : dto.notes());
    }

    private static Set<String> toStringSet(List<String> values) {
        return values == null ? Set.of() : new LinkedHashSet<>(values);
    }

    private static Set<DayOfWeek> toDayOfWeekSet(List<String> values) {
        if (values == null) {
            return Set.of();
        }
        return values.stream()
                .map(DayOfWeek::valueOf)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * 字段名与 employees.json 键一一对应。
     */
    private record EmployeeDto(
            String id,
            String name,
            List<String> skills,
            List<String> preferredShiftTypes,
            List<String> preferredRestDays,
            String notes) {
    }
}
