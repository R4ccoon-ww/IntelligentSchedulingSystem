package com.scheduling.cli;

import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.ShiftSlot;
import com.scheduling.validator.ValidationReport;
import com.scheduling.validator.ValidatorService;

import java.util.ArrayList;
import java.util.List;

/**
 * 多策略对比：在同一问题上分别运行贪心 baseline 与 Timefold，产出各策略的
 * 硬分、软分、满足率与耗时。
 */
public class ComparisonReport {

    private final ValidatorService validatorService = new ValidatorService();

    /**
     * 单个策略的对比结果。
     *
     * @param name             策略名
     * @param hardScore        硬分（0 = 全部硬约束满足）
     * @param softScore        软分
     * @param satisfactionRate 满足率（已指派槽位 / 总槽位，0..1）
     * @param durationMillis   求解耗时（毫秒）
     */
    public record StrategyResult(String name, int hardScore, int softScore,
                                 double satisfactionRate, long durationMillis) {

        public String toLine() {
            return String.format("%-10s | 硬分=%d | 软分=%d | 满足率=%.1f%% | 耗时=%dms",
                    name, hardScore, softScore, satisfactionRate * 100, durationMillis);
        }
    }

    /**
     * 在同一问题上对比贪心与 Timefold 两种策略。
     */
    public List<StrategyResult> compare(List<ShiftSlot> slots, List<Employee> employees,
                                        List<Leave> leaves, LaborRules rules) {
        List<StrategyResult> results = new ArrayList<>();
        results.add(run(new GreedyStrategy(), "greedy", slots, employees, leaves, rules));
        results.add(run(new TimefoldStrategy(), "timefold", slots, employees, leaves, rules));
        return results;
    }

    private StrategyResult run(Strategy strategy, String name, List<ShiftSlot> slots,
                               List<Employee> employees, List<Leave> leaves, LaborRules rules) {
        long start = System.nanoTime();
        List<ShiftSlot> solved = strategy.solve(slots, employees, leaves, rules);
        long durationMillis = (System.nanoTime() - start) / 1_000_000;

        ValidationReport report = validatorService.validate(solved, employees, leaves, rules);
        int assigned = (int) solved.stream().filter(s -> s.getEmployee() != null).count();
        double satisfactionRate = solved.isEmpty() ? 0.0 : (double) assigned / solved.size();

        return new StrategyResult(name, report.breakdown().hardScore(),
                report.breakdown().softScore(), satisfactionRate, durationMillis);
    }

    public String render(List<StrategyResult> results) {
        StringBuilder sb = new StringBuilder("策略对比:\n");
        for (StrategyResult result : results) {
            sb.append("  ").append(result.toLine()).append('\n');
        }
        return sb.toString();
    }
}
