package com.scheduling.validator;

import com.scheduling.domain.LaborRules;
import com.scheduling.domain.ShiftSlot;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * H5 劳动规则检查：5 条子规则（每日工时、每周工时、连续工作天数、班间休息、每周休息天数）。
 *
 * <p>与求解器零依赖，从已求解槽位按员工重新聚合判断。每条子规则单独暴露，便于独立测试；
 * {@link #check(List, LaborRules)} 聚合全部子规则的违规。</p>
 */
public class LaborRuleChecker {

    public static final String CONSTRAINT_ID = "H5";
    public static final String CONSTRAINT_NAME = "劳动规则";
    public static final int WEIGHT = 10;

    public List<Violation> check(List<ShiftSlot> slots, LaborRules rules) {
        List<Violation> violations = new ArrayList<>();
        violations.addAll(checkDailyHours(slots, rules));
        violations.addAll(checkWeeklyHours(slots, rules));
        violations.addAll(checkConsecutiveDays(slots, rules));
        violations.addAll(checkRestBetweenShifts(slots, rules));
        violations.addAll(checkRestDaysPerWeek(slots, rules));
        return violations;
    }

    public List<Violation> checkDailyHours(List<ShiftSlot> slots, LaborRules rules) {
        List<Violation> violations = new ArrayList<>();
        for (Map.Entry<String, List<ShiftSlot>> group : groupByEmployee(slots).entrySet()) {
            Map<LocalDate, Duration> daily = new HashMap<>();
            for (ShiftSlot slot : group.getValue()) {
                daily.merge(slot.getDate(), durationOf(slot), Duration::plus);
            }
            for (Duration hours : daily.values()) {
                if (hours.compareTo(Duration.ofHours(rules.maxDailyHours())) > 0) {
                    violations.add(violation(group.getKey(),
                            "每日工时 " + hours.toHours() + "h > 上限 " + rules.maxDailyHours() + "h"));
                }
            }
        }
        return violations;
    }

    public List<Violation> checkWeeklyHours(List<ShiftSlot> slots, LaborRules rules) {
        List<Violation> violations = new ArrayList<>();
        for (Map.Entry<String, List<ShiftSlot>> group : groupByEmployee(slots).entrySet()) {
            Duration weekly = Duration.ZERO;
            for (ShiftSlot slot : group.getValue()) {
                weekly = weekly.plus(durationOf(slot));
            }
            if (weekly.toMinutes() > rules.maxWeeklyHours() * 60L) {
                violations.add(violation(group.getKey(),
                        "每周工时 " + weekly.toHours() + "h > 上限 " + rules.maxWeeklyHours() + "h"));
            }
        }
        return violations;
    }

    public List<Violation> checkConsecutiveDays(List<ShiftSlot> slots, LaborRules rules) {
        List<Violation> violations = new ArrayList<>();
        for (Map.Entry<String, List<ShiftSlot>> group : groupByEmployee(slots).entrySet()) {
            List<LocalDate> dates = group.getValue().stream()
                    .map(ShiftSlot::getDate).distinct().sorted().toList();
            long maxRun = maxConsecutiveDays(dates);
            if (maxRun > rules.maxConsecutiveDays()) {
                violations.add(violation(group.getKey(),
                        "连续工作 " + maxRun + " 天 > 上限 " + rules.maxConsecutiveDays() + " 天"));
            }
        }
        return violations;
    }

    public List<Violation> checkRestBetweenShifts(List<ShiftSlot> slots, LaborRules rules) {
        List<Violation> violations = new ArrayList<>();
        for (Map.Entry<String, List<ShiftSlot>> group : groupByEmployee(slots).entrySet()) {
            List<ShiftSlot> sorted = group.getValue().stream()
                    .sorted(Comparator.comparing(ShiftSlot::getStartAt)).toList();
            boolean insufficient = false;
            for (int i = 0; i + 1 < sorted.size(); i++) {
                Duration rest = Duration.between(sorted.get(i).getEndAt(), sorted.get(i + 1).getStartAt());
                if (!rest.isNegative() && rest.toMinutes() < rules.minRestHours() * 60L) {
                    insufficient = true;
                    break;
                }
            }
            if (insufficient) {
                violations.add(violation(group.getKey(), "班间休息不足 " + rules.minRestHours() + "h"));
            }
        }
        return violations;
    }

    public List<Violation> checkRestDaysPerWeek(List<ShiftSlot> slots, LaborRules rules) {
        List<Violation> violations = new ArrayList<>();
        for (Map.Entry<String, List<ShiftSlot>> group : groupByEmployee(slots).entrySet()) {
            long workingDays = group.getValue().stream().map(ShiftSlot::getDate).distinct().count();
            if (7 - workingDays < rules.minRestDaysPerWeek()) {
                violations.add(violation(group.getKey(),
                        "每周休息 " + (7 - workingDays) + " 天 < 要求 " + rules.minRestDaysPerWeek() + " 天"));
            }
        }
        return violations;
    }

    private static Map<String, List<ShiftSlot>> groupByEmployee(List<ShiftSlot> slots) {
        Map<String, List<ShiftSlot>> map = new LinkedHashMap<>();
        for (ShiftSlot slot : slots) {
            if (slot.getEmployee() == null) {
                continue;
            }
            map.computeIfAbsent(slot.getEmployee().id(), k -> new ArrayList<>()).add(slot);
        }
        return map;
    }

    private static Duration durationOf(ShiftSlot slot) {
        return Duration.between(slot.getStartAt(), slot.getEndAt());
    }

    private static long maxConsecutiveDays(List<LocalDate> dates) {
        if (dates.isEmpty()) {
            return 0;
        }
        long maxRun = 1;
        long run = 1;
        for (int i = 1; i < dates.size(); i++) {
            if (dates.get(i).equals(dates.get(i - 1).plusDays(1))) {
                run++;
                maxRun = Math.max(maxRun, run);
            } else {
                run = 1;
            }
        }
        return maxRun;
    }

    private static Violation violation(String employeeId, String reason) {
        return new Violation(CONSTRAINT_ID, CONSTRAINT_NAME, "硬", employeeId + "(" + reason + ")");
    }
}
