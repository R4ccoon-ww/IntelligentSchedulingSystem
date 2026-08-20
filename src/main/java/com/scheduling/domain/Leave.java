package com.scheduling.domain;

import java.time.LocalDate;

/**
 * 请假（某员工在某日期范围内的不可用安排，范围可跨天）。
 *
 * @param employeeId 员工编号
 * @param startDate  开始日期（含）
 * @param endDate    结束日期（含）
 */
public record Leave(String employeeId, LocalDate startDate, LocalDate endDate) {
}
