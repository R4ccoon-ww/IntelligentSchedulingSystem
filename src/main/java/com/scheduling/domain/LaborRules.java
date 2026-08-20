package com.scheduling.domain;

/**
 * 劳动规则（可配置阈值，缺省时使用默认值）。
 *
 * @param maxDailyHours       每日最长工时（小时）
 * @param maxWeeklyHours      每周最长工时（小时）
 * @param maxConsecutiveDays  最长连续工作天数
 * @param minRestHours        班间最短休息（小时）
 * @param minRestDaysPerWeek  每周最少休息天数
 */
public record LaborRules(
        int maxDailyHours,
        int maxWeeklyHours,
        int maxConsecutiveDays,
        int minRestHours,
        int minRestDaysPerWeek) {
}
