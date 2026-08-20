package com.scheduling.domain;

import java.time.LocalDate;

/**
 * 客流统计条目（过去 4 周按时间桶统计）。
 *
 * @param date       日期
 * @param timeBucket 时间桶（如 "08:00-09:00"）
 * @param count      该时间桶客流人数
 */
public record TrafficEntry(LocalDate date, String timeBucket, int count) {
}
