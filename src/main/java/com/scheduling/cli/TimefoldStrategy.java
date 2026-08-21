package com.scheduling.cli;

import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.ShiftSlot;
import com.scheduling.solver.Schedule;
import com.scheduling.solver.SchedulerService;

import java.time.LocalDate;
import java.util.List;

/**
 * Timefold 策略：包装 {@link SchedulerService}（固定随机种子），把输入组装成
 * {@link Schedule} 求解后返回指派后的槽位。
 *
 * <p>{@link Schedule} 的 {@code weekStart} 不参与任何约束，仅作问题事实；此处取槽位最早日期，
 * 空槽位回退到固定日期以保证可复现。</p>
 */
public class TimefoldStrategy implements Strategy {

    private static final LocalDate FALLBACK_WEEK_START = LocalDate.of(2026, 8, 24);

    private final SchedulerService schedulerService;

    public TimefoldStrategy() {
        this(new SchedulerService());
    }

    public TimefoldStrategy(SchedulerService schedulerService) {
        this.schedulerService = schedulerService;
    }

    @Override
    public List<ShiftSlot> solve(List<ShiftSlot> slots, List<Employee> employees,
                                 List<Leave> leaves, LaborRules rules) {
        LocalDate weekStart = slots.stream()
                .map(ShiftSlot::getDate)
                .min(LocalDate::compareTo)
                .orElse(FALLBACK_WEEK_START);
        Schedule problem = new Schedule(weekStart, slots, employees, leaves, rules);
        Schedule solution = schedulerService.solve(problem);
        return solution.getSlots();
    }
}
