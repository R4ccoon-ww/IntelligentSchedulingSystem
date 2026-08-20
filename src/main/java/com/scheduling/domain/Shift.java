package com.scheduling.domain;

import java.time.LocalTime;
import java.util.Map;

/**
 * 班次（一类工作时段）。
 *
 * @param id              班次编号（如 "morning"）
 * @param name            班次名称（如 "早班"）
 * @param start           开始时间
 * @param end             结束时间
 * @param crossesMidnight 是否跨午夜（结束不晚于开始）
 * @param requiredBySkill 按技能指定的所需人数（如 收银×2、主管×1）
 */
public record Shift(
        String id,
        String name,
        LocalTime start,
        LocalTime end,
        boolean crossesMidnight,
        Map<String, Integer> requiredBySkill) {
}
