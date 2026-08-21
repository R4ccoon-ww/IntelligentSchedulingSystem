package com.scheduling.validator;

import com.scheduling.domain.Employee;
import com.scheduling.domain.ShiftSlot;

import java.util.ArrayList;
import java.util.List;

/**
 * H3 不重叠检查：同一员工不得被同时派到时间重叠的两个槽位。
 *
 * <p>与求解器零依赖，按绝对起止时间（半开区间 {@code [startAt, endAt)}）重新判断：
 * {@code a.start < b.end && b.start < a.end} 即重叠（起止完全相同的槽位也视为重叠）。</p>
 */
public class OverlapChecker {

    public static final String CONSTRAINT_ID = "H3";
    public static final String CONSTRAINT_NAME = "不重叠";
    public static final int WEIGHT = 100000;

    public List<Violation> check(List<ShiftSlot> slots) {
        List<Violation> violations = new ArrayList<>();
        for (int i = 0; i < slots.size(); i++) {
            ShiftSlot a = slots.get(i);
            Employee aEmployee = a.getEmployee();
            if (aEmployee == null) {
                continue;
            }
            for (int j = i + 1; j < slots.size(); j++) {
                ShiftSlot b = slots.get(j);
                Employee bEmployee = b.getEmployee();
                if (bEmployee == null || !aEmployee.equals(bEmployee)) {
                    continue;
                }
                if (overlaps(a, b)) {
                    violations.add(new Violation(CONSTRAINT_ID, CONSTRAINT_NAME, "硬",
                            Violation.slotLabel(a) + " → " + aEmployee.id() + "(与另一槽位时间重叠)"));
                }
            }
        }
        return violations;
    }

    private static boolean overlaps(ShiftSlot a, ShiftSlot b) {
        return a.getStartAt().isBefore(b.getEndAt()) && b.getStartAt().isBefore(a.getEndAt());
    }
}
