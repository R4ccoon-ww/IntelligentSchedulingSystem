package com.scheduling.demand;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 技能拆分：把总人数按 {@code requiredBySkill} 的相对配比拆分到各技能。
 */
public class SkillAllocator {

    /**
     * 按相对配比把 {@code total} 拆到各技能。
     *
     * @return 每个技能对应的人数；{@code Σw == 0} 时返回空 Map。
     *         配比为正但四舍五入为 0 的技能至少分配 1 人；配比为 0 的技能分配 0 人。
     */
    public Map<String, Integer> allocate(int total, Map<String, Integer> requiredBySkill) {
        int weightSum = requiredBySkill.values().stream().mapToInt(Integer::intValue).sum();
        if (weightSum == 0) {
            return new LinkedHashMap<>();
        }

        Map<String, Integer> result = new LinkedHashMap<>();
        // 按技能名排序迭代，保证结果槽位顺序可复现，与输入 Map 的迭代顺序无关。
        for (String skill : requiredBySkill.keySet().stream().sorted().toList()) {
            int weight = requiredBySkill.get(skill);
            int count = weight > 0
                    ? Math.max(1, (int) Math.round(total * weight / (double) weightSum))
                    : 0;
            result.put(skill, count);
        }
        return result;
    }
}
