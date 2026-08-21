package com.scheduling.validator;

import com.scheduling.domain.ShiftSlot;

import java.time.Duration;

/**
 * 槽位时长的统一计算，供校验器内的公平统计（{@link FairnessScorer}）与
 * 劳动规则检查（{@link LaborRuleChecker}）复用，避免重复实现。
 */
final class DurationUtil {

    private DurationUtil() {
    }

    static Duration durationOf(ShiftSlot slot) {
        return Duration.between(slot.getStartAt(), slot.getEndAt());
    }
}
