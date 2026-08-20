package com.scheduling.domain;

import java.time.DayOfWeek;
import java.util.Set;

/**
 * 员工（不可变领域实体）。
 *
 * @param id                  员工编号
 * @param name                姓名
 * @param skills              技能集合（二元标签，无等级）
 * @param preferredShiftTypes 偏好的班次类型集合
 * @param preferredRestDays   偏好的休息日集合（周几）
 * @param notes               备注（不透明自由文本，不参与约束/打分）
 */
public record Employee(
        String id,
        String name,
        Set<String> skills,
        Set<String> preferredShiftTypes,
        Set<DayOfWeek> preferredRestDays,
        String notes) {
}
