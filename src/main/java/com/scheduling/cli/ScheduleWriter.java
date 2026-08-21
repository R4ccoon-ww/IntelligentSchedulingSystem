package com.scheduling.cli;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.scheduling.domain.ShiftSlot;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 排班输出写出器：把已指派的槽位渲染为 {@code schedule.json}（扁平指派列表）。
 *
 * <p>仅写入已指派（{@code employee != null}）的槽位；未指派槽位由 validator 写入
 * {@code violations.txt}。assignments 按 {@code (date, shiftId, skill, employeeId)} 稳定排序。</p>
 */
public class ScheduleWriter {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final ObjectMapper objectMapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public void write(Path target, LocalDate weekStart, List<ShiftSlot> slots) throws IOException {
        Files.writeString(target, render(weekStart, slots), StandardCharsets.UTF_8);
    }

    public String render(LocalDate weekStart, List<ShiftSlot> slots) {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("weekStart", weekStart.toString());

        List<Map<String, Object>> assignments = new ArrayList<>();
        slots.stream()
                .filter(slot -> slot.getEmployee() != null)
                .sorted(Comparator
                        .comparing(ShiftSlot::getDate)
                        .thenComparing(slot -> slot.getShift().id())
                        .thenComparing(ShiftSlot::getSkill)
                        .thenComparing(slot -> slot.getEmployee().id()))
                .forEach(slot -> {
                    Map<String, Object> assignment = new LinkedHashMap<>();
                    assignment.put("date", slot.getDate().toString());
                    assignment.put("shiftId", slot.getShift().id());
                    assignment.put("shiftName", slot.getShift().name());
                    assignment.put("start", slot.getStartAt().format(TIME));
                    assignment.put("end", slot.getEndAt().format(TIME));
                    assignment.put("skill", slot.getSkill());
                    assignment.put("employeeId", slot.getEmployee().id());
                    assignment.put("employeeName", slot.getEmployee().name());
                    assignments.add(assignment);
                });
        root.put("assignments", assignments);

        try {
            return objectMapper.writeValueAsString(root);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("无法序列化 schedule.json", e);
        }
    }
}
