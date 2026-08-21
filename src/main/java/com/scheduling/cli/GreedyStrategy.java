package com.scheduling.cli;

import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.ShiftSlot;
import com.scheduling.validator.LaborRuleChecker;
import com.scheduling.validator.LeaveChecker;
import com.scheduling.validator.OverlapChecker;
import com.scheduling.validator.SkillChecker;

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
 *   <li>硬约束（H2 技能 / H3 重叠 / H4 请假 / H5 劳动规则）复用独立校验器的 checker 判定，避免与 validator 规则漂移。</li>
 * </ol>
 *
 * <p>对入参槽位做防御性拷贝，不修改调用方列表。</p>
 */
public class GreedyStrategy implements Strategy {

    private final SkillChecker skillChecker = new SkillChecker();
    private final OverlapChecker overlapChecker = new OverlapChecker();
    private final LeaveChecker leaveChecker = new LeaveChecker();
    private final LaborRuleChecker laborRuleChecker = new LaborRuleChecker();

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

    /**
     * 判断把 {@code employee} 指派到 {@code slot}（叠加该员工已指派的 {@code assigned}）
     * 是否不违反任何硬约束。约束语义复用独立校验器的 checker，保证与 validator 一致。
     */
    private boolean isEligible(ShiftSlot slot, Employee employee, List<Leave> leaves,
                               LaborRules rules, List<ShiftSlot> assigned) {
        slot.setEmployee(employee);
        try {
            List<ShiftSlot> candidate = new ArrayList<>(assigned.size() + 1);
            candidate.add(slot);
            candidate.addAll(assigned);
            return skillChecker.check(candidate).isEmpty()
                    && overlapChecker.check(candidate).isEmpty()
                    && leaveChecker.check(candidate, leaves).isEmpty()
                    && laborRuleChecker.check(candidate, rules).isEmpty();
        } finally {
            slot.setEmployee(null);
        }
    }
}
