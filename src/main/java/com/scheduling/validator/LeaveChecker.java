package com.scheduling.validator;

import com.scheduling.domain.Employee;
import com.scheduling.domain.Leave;
import com.scheduling.domain.ShiftSlot;

import java.util.ArrayList;
import java.util.List;

/**
 * H4 请假检查：被派员工在槽位日期处于请假（可跨天）范围内即违规。
 *
 * <p>与求解器零依赖，重新判断：{@code leave.startDate <= slot.date <= leave.endDate}。</p>
 */
public class LeaveChecker {

    public static final String CONSTRAINT_ID = "H4";
    public static final String CONSTRAINT_NAME = "请假";
    public static final int WEIGHT = 10000;

    public List<Violation> check(List<ShiftSlot> slots, List<Leave> leaves) {
        List<Violation> violations = new ArrayList<>();
        for (ShiftSlot slot : slots) {
            Employee employee = slot.getEmployee();
            if (employee == null) {
                continue;
            }
            for (Leave leave : leaves) {
                if (leave.employeeId().equals(employee.id())
                        && !leave.startDate().isAfter(slot.getDate())
                        && !leave.endDate().isBefore(slot.getDate())) {
                    violations.add(new Violation(CONSTRAINT_ID, CONSTRAINT_NAME, "硬",
                            Violation.slotLabel(slot) + " → " + employee.id()
                                    + "(处于请假 " + leave.startDate() + "~" + leave.endDate() + ")"));
                }
            }
        }
        return violations;
    }
}
