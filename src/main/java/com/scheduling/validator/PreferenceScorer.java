package com.scheduling.validator;

import com.scheduling.domain.Employee;
import com.scheduling.domain.ShiftSlot;

import java.time.DayOfWeek;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 软约束 S1/S2 统计（命中加分）。
 *
 * <ul>
 *   <li>S1 偏好班次类型：员工被排到偏好的班次类型，每命中 +1。</li>
 *   <li>S2 偏好休息日：员工在偏好的休息日（周几）确实无班，每命中 +1。
 *       与求解器一致，仅统计至少有一个已指派槽位的员工。</li>
 * </ul>
 */
public class PreferenceScorer {

    public int s1(List<ShiftSlot> slots) {
        int hits = 0;
        for (ShiftSlot slot : slots) {
            Employee employee = slot.getEmployee();
            if (employee != null && employee.preferredShiftTypes().contains(slot.getShift().name())) {
                hits++;
            }
        }
        return hits;
    }

    public int s2(List<ShiftSlot> slots, List<Employee> employees) {
        Set<String> assignedIds = new HashSet<>();
        Map<String, Set<DayOfWeek>> workedDays = new HashMap<>();
        for (ShiftSlot slot : slots) {
            Employee employee = slot.getEmployee();
            if (employee == null) {
                continue;
            }
            assignedIds.add(employee.id());
            workedDays.computeIfAbsent(employee.id(), k -> EnumSet.noneOf(DayOfWeek.class))
                    .add(slot.getDate().getDayOfWeek());
        }

        int hits = 0;
        for (Employee employee : employees) {
            if (!assignedIds.contains(employee.id())) {
                continue;
            }
            Set<DayOfWeek> worked = workedDays.getOrDefault(employee.id(), Set.of());
            for (DayOfWeek day : employee.preferredRestDays()) {
                if (!worked.contains(day)) {
                    hits++;
                }
            }
        }
        return hits;
    }
}
