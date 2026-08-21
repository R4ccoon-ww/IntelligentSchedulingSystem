package com.scheduling.cli;

import com.scheduling.domain.ShiftSlot;
import com.scheduling.validator.ValidationReport;
import com.scheduling.validator.Violation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 结果分析报告：满足率、违规汇总与优化建议。
 */
public class AnalysisReport {

    /**
     * 渲染结果分析文本。
     *
     * @param solved 已求解的槽位列表
     * @param report 独立校验结果
     */
    public String render(List<ShiftSlot> solved, ValidationReport report) {
        int total = solved.size();
        int assigned = (int) solved.stream().filter(s -> s.getEmployee() != null).count();
        double satisfactionRate = total == 0 ? 0.0 : (double) assigned / total;

        Map<String, Integer> hardCounts = new TreeMap<>();
        for (Violation violation : report.violations()) {
            hardCounts.merge(violation.constraintId(), 1, Integer::sum);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("## 结果分析\n\n");
        sb.append("满足率: ").append(assigned).append('/').append(total)
                .append(" (").append(String.format("%.1f%%", satisfactionRate * 100)).append(")\n\n");

        sb.append("硬约束违规: ").append(report.violations().size()).append(" 条\n");
        for (Map.Entry<String, Integer> entry : hardCounts.entrySet()) {
            sb.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append(" 条\n");
        }

        sb.append('\n').append(report.breakdown().toText()).append("\n\n");

        sb.append("优化建议:\n");
        List<String> suggestions = suggestions(hardCounts);
        if (suggestions.isEmpty()) {
            sb.append("- 硬约束全部满足，无需优化。\n");
        } else {
            for (String suggestion : suggestions) {
                sb.append("- ").append(suggestion).append('\n');
            }
        }
        return sb.toString();
    }

    private List<String> suggestions(Map<String, Integer> hardCounts) {
        List<String> result = new ArrayList<>();
        if (hardCounts.getOrDefault("H1", 0) > 0) {
            result.add("人手不足：存在未指派槽位，建议增加员工或降低班次所需人数。");
        }
        if (hardCounts.getOrDefault("H2", 0) > 0) {
            result.add("技能不匹配：存在技能缺失的指派，建议补充培训或调整班次技能要求。");
        }
        if (hardCounts.getOrDefault("H3", 0) > 0) {
            result.add("时间重叠：同一员工被重复指派，建议检查排班逻辑。");
        }
        if (hardCounts.getOrDefault("H4", 0) > 0) {
            result.add("请假冲突：请假期间被指派，建议检查请假数据。");
        }
        if (hardCounts.getOrDefault("H5", 0) > 0) {
            result.add("劳动规则违规：工时/连续/休息超限，建议分散排班。");
        }
        return result;
    }
}
