package com.scheduling.io;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.scheduling.domain.Leave;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * 解析 leaves.json（JSON 数组）为 {@link Leave} 列表。
 *
 * <p>解析到私有 DTO 后再映射为领域 record，使领域对象与 JSON 结构解耦。
 * 解析失败时抛出异常（fail-fast），由上层处理。</p>
 */
public class LeaveParser {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Leave> parse(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file)) {
            return parse(reader);
        }
    }

    public List<Leave> parse(Reader reader) throws IOException {
        List<LeaveDto> dtos = objectMapper.readValue(reader, new TypeReference<>() {
        });
        return dtos.stream().map(this::toLeave).toList();
    }

    private Leave toLeave(LeaveDto dto) {
        return new Leave(
                dto.employeeId(),
                LocalDate.parse(dto.startDate()),
                LocalDate.parse(dto.endDate()));
    }

    /**
     * 字段名与 leaves.json 键一一对应。
     */
    private record LeaveDto(
            String employeeId,
            String startDate,
            String endDate) {
    }
}
