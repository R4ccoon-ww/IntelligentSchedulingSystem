package com.scheduling.validator;

import com.scheduling.domain.ShiftSlot;

import java.util.ArrayList;
import java.util.List;

/**
 * H1 人数检查：每个槽位必须恰好指派一名员工。
 *
 * <p>与求解器零依赖，从已求解的槽位列表重新判断：{@code slot.employee == null} 即违规。</p>
 */
public class HeadcountChecker {

    public static final String CONSTRAINT_ID = "H1";
    public static final String CONSTRAINT_NAME = "人数";
    public static final int WEIGHT = 100;

    public List<Violation> check(List<ShiftSlot> slots) {
        List<Violation> violations = new ArrayList<>();
        for (ShiftSlot slot : slots) {
            if (slot.getEmployee() == null) {
                violations.add(new Violation(CONSTRAINT_ID, CONSTRAINT_NAME, "硬",
                        Violation.slotLabel(slot) + " → (未指派)"));
            }
        }
        return violations;
    }
}
