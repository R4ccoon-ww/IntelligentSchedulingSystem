package com.scheduling.cli;

import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.ShiftSlot;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 贪心 baseline 策略：确定性、无随机。
 *
 * <ol>
 *   <li>槽位按稀缺度（可选员工数）升序，越稀缺越先填；</li>
 *   <li>每个槽位从可选员工中选软分贡献（S1 偏好班次类型命中）最大者，平局按员工 id；</li>
 *   <li>无可选员工则留空（未指派）；</li>
 *   <li>增量保证 H3 不重叠与 H5 劳动规则不被违反。</li>
 * </ol>
 *
 * <p>对入参槽位做防御性拷贝，不修改调用方列表。</p>
 */
public class GreedyStrategy implements Strategy {

    @Override
    public List<ShiftSlot> solve(List<ShiftSlot> slots, List<Employee> employees,
                                 List<Leave> leaves, LaborRules rules) {
        List<ShiftSlot> working = copy(slots);

        List<ShiftSlot> ordered = new ArrayList<>(working);
        ordered.sort(Comparator
                .comparingInt((ShiftSlot s) -> eligibleCount(s, employees, leaves, rules))
                .thenComparingLong(ShiftSlot::getId));

        Map<String, List<ShiftSlot>> assignedByEmployee = new HashMap<>();

        for (ShiftSlot slot : ordered) {
            Employee best = null;
            int bestPreference = -1;
            for (Employee employee : employees) {
                List<ShiftSlot> assigned = assignedByEmployee.getOrDefault(employee.id(), List.of());
                if (!isEligible(slot, employee, leaves, rules, assigned)) {
                    continue;
                }
                int preference = employee.preferredShiftTypes().contains(slot.getShift().name()) ? 1 : 0;
                if (best == null
                        || preference > bestPreference
                        || (preference == bestPreference && employee.id().compareTo(best.id()) < 0)) {
                    best = employee;
                    bestPreference = preference;
                }
            }
            if (best != null) {
                slot.setEmployee(best);
                assignedByEmployee.computeIfAbsent(best.id(), k -> new ArrayList<>()).add(slot);
            }
        }
        return working;
    }

    private List<ShiftSlot> copy(List<ShiftSlot> slots) {
        List<ShiftSlot> copies = new ArrayList<>(slots.size());
        for (ShiftSlot slot : slots) {
            copies.add(new ShiftSlot(slot.getId(), slot.getDate(), slot.getShift(),
                    slot.getSkill(), slot.getStartAt(), slot.getEndAt()));
        }
        return copies;
    }

    private int eligibleCount(ShiftSlot slot, List<Employee> employees, List<Leave> leaves, LaborRules rules) {
        int count = 0;
        for (Employee employee : employees) {
            if (isEligible(slot, employee, leaves, rules, List.of())) {
                count++;
            }
        }
        return count;
    }

    private boolean isEligible(ShiftSlot slot, Employee employee, List<Leave> leaves,
                               LaborRules rules, List<ShiftSlot> assigned) {
        if (!employee.skills().contains(slot.getSkill())) {
            return false;
        }
        if (isOnLeave(employee.id(), slot.getDate(), leaves)) {
            return false;
        }
        for (ShiftSlot other : assigned) {
            if (overlaps(slot, other)) {
                return false;
            }
        }
        return respectsLaborRules(slot, assigned, rules);
    }

    private boolean isOnLeave(String employeeId, LocalDate date, List<Leave> leaves) {
        for (Leave leave : leaves) {
            if (leave.employeeId().equals(employeeId)
                    && !leave.startDate().isAfter(date)
                    && !leave.endDate().isBefore(date)) {
                return true;
            }
        }
        return false;
    }

    private boolean overlaps(ShiftSlot a, ShiftSlot b) {
        return a.getStartAt().isBefore(b.getEndAt()) && b.getStartAt().isBefore(a.getEndAt());
    }

    private boolean respectsLaborRules(ShiftSlot slot, List<ShiftSlot> assigned, LaborRules rules) {
        long slotMinutes = durationMinutes(slot);
        long dailyMinutes = slotMinutes;
        long weeklyMinutes = slotMinutes;
        List<LocalDate> dates = new ArrayList<>();
        dates.add(slot.getDate());
        for (ShiftSlot other : assigned) {
            if (other.getDate().equals(slot.getDate())) {
                dailyMinutes += durationMinutes(other);
            }
            weeklyMinutes += durationMinutes(other);
            dates.add(other.getDate());
        }

        if (dailyMinutes > rules.maxDailyHours() * 60L) {
            return false;
        }
        if (weeklyMinutes > rules.maxWeeklyHours() * 60L) {
            return false;
        }
        if (maxConsecutiveDays(dates) > rules.maxConsecutiveDays()) {
            return false;
        }
        long workingDays = dates.stream().distinct().count();
        if (7 - workingDays < rules.minRestDaysPerWeek()) {
            return false;
        }

        List<ShiftSlot> all = new ArrayList<>(assigned);
        all.add(slot);
        all.sort(Comparator.comparing(ShiftSlot::getStartAt));
        for (int i = 0; i + 1 < all.size(); i++) {
            Duration rest = Duration.between(all.get(i).getEndAt(), all.get(i + 1).getStartAt());
            if (!rest.isNegative() && rest.toMinutes() < rules.minRestHours() * 60L) {
                return false;
            }
        }
        return true;
    }

    private long durationMinutes(ShiftSlot slot) {
        return Duration.between(slot.getStartAt(), slot.getEndAt()).toMinutes();
    }

    private static long maxConsecutiveDays(List<LocalDate> dates) {
        List<LocalDate> sorted = dates.stream().distinct().sorted().toList();
        if (sorted.isEmpty()) {
            return 0;
        }
        long maxRun = 1;
        long run = 1;
        for (int i = 1; i < sorted.size(); i++) {
            if (sorted.get(i).equals(sorted.get(i - 1).plusDays(1))) {
                run++;
                maxRun = Math.max(maxRun, run);
            } else {
                run = 1;
            }
        }
        return maxRun;
    }
}
