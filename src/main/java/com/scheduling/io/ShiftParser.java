package com.scheduling.io;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.scheduling.domain.Shift;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * 解析 shifts.json（JSON 数组）为 {@link Shift} 列表。
 *
 * <p>解析到私有 DTO 后再映射为领域 record；{@code crossesMidnight}
 * 由结束时间是否不晚于开始时间推导。</p>
 */
public class ShiftParser {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Shift> parse(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file)) {
            return parse(reader);
        }
    }

    public List<Shift> parse(Reader reader) throws IOException {
        List<ShiftDto> dtos = objectMapper.readValue(reader, new TypeReference<>() {
        });
        return dtos.stream().map(this::toShift).toList();
    }

    private Shift toShift(ShiftDto dto) {
        LocalTime start = LocalTime.parse(dto.start());
        LocalTime end = LocalTime.parse(dto.end());
        boolean crossesMidnight = end.isBefore(start) || end.equals(start);
        return new Shift(
                dto.id(),
                dto.name(),
                start,
                end,
                crossesMidnight,
                dto.requiredBySkill() == null ? Map.of() : dto.requiredBySkill());
    }

    /**
     * 字段名与 shifts.json 键一一对应。
     */
    private record ShiftDto(
            String id,
            String name,
            String start,
            String end,
            Map<String, Integer> requiredBySkill) {
    }
}
