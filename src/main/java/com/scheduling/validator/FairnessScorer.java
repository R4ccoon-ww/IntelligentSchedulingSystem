package com.scheduling.validator;

import com.scheduling.domain.Employee;
import com.scheduling.domain.ShiftSlot;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 软约束 S3 公平统计（偏离平均值计罚）。
 *
 * <p>对每个已指派员工，计算其周总工时与全体平均工时的绝对差（向下取整到整小时）并累加。</p>
 */
public class FairnessScorer {

    public int s3(List<ShiftSlot> slots) {
        Map<String, Duration> hoursPerEmployee = new LinkedHashMap<>();
        for (ShiftSlot slot : slots) {
            Employee employee = slot.getEmployee();
            if (employee == null) {
                continue;
            }
            hoursPerEmployee.merge(employee.id(), durationOf(slot), Duration::plus);
        }
        if (hoursPerEmployee.isEmpty()) {
            return 0;
        }

        Duration sum = Duration.ZERO;
        for (Duration hours : hoursPerEmployee.values()) {
            sum = sum.plus(hours);
        }
        Duration average = sum.dividedBy(hoursPerEmployee.size());
        long averageMinutes = average.toMinutes();

        int penalty = 0;
        for (Duration hours : hoursPerEmployee.values()) {
            long diffMinutes = Math.abs(hours.toMinutes() - averageMinutes);
            penalty += (int) (diffMinutes / 60);
        }
        return penalty;
    }

    private static Duration durationOf(ShiftSlot slot) {
        return Duration.between(slot.getStartAt(), slot.getEndAt());
    }
}
