package com.scheduling.validator;

import com.scheduling.domain.ShiftSlot;

/**
 * 一条独立的违规记录（仅硬约束 H1–H5 产生违规；软约束只计分）。
 *
 * @param constraintId   约束编号，如 {@code H3}
 * @param constraintName 约束名称，如 {@code 不重叠}
 * @param severity       严重级别，硬约束固定为 {@code 硬}
 * @param detail         涉及的槽位/员工与原因，如 {@code 2026-08-24 早班 收银 → E001(与另一槽位时间重叠)}
 */
public record Violation(String constraintId, String constraintName, String severity, String detail) {

    /**
     * 渲染为 violations.txt 中的一行。
     */
    public String toLine() {
        return "[" + severity + "] " + constraintId + " " + constraintName + " | " + detail;
    }

    /**
     * 槽位位置标签：日期 + 班次名称 + 技能。
     */
    public static String slotLabel(ShiftSlot slot) {
        return slot.getDate() + " " + slot.getShift().name() + " " + slot.getSkill();
    }
}
