package com.scheduling.validator;

import com.scheduling.domain.Employee;
import com.scheduling.domain.ShiftSlot;

import java.util.ArrayList;
import java.util.List;

/**
 * H2 技能覆盖检查：被派员工必须拥有该槽位要求的技能。
 *
 * <p>与求解器零依赖，重新判断：{@code employee != null && !employee.skills.contains(slot.skill)} 即违规。</p>
 */
public class SkillChecker {

    public static final String CONSTRAINT_ID = "H2";
    public static final String CONSTRAINT_NAME = "技能覆盖";
    public static final int WEIGHT = 1000;

    public List<Violation> check(List<ShiftSlot> slots) {
        List<Violation> violations = new ArrayList<>();
        for (ShiftSlot slot : slots) {
            Employee employee = slot.getEmployee();
            if (employee != null && !employee.skills().contains(slot.getSkill())) {
                violations.add(new Violation(CONSTRAINT_ID, CONSTRAINT_NAME, "硬",
                        Violation.slotLabel(slot) + " → " + employee.id()
                                + "(缺\"" + slot.getSkill() + "\"技能)"));
            }
        }
        return violations;
    }
}
