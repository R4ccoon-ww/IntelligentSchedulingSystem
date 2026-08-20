package com.scheduling.demand;

/**
 * 人数换算：将预测客流换算为所需总人数。
 */
public class StaffingCalculator {

    /**
     * 由预测客流与每人服务容量换算所需人数。
     *
     * @param forecast            预测客流（可为分数）
     * @param capacityPerEmployee 每人服务容量
     * @return max(0, ceil(forecast / capacity))
     */
    public int headcount(double forecast, int capacityPerEmployee) {
        if (capacityPerEmployee <= 0) {
            throw new IllegalArgumentException(
                    "capacityPerEmployee must be positive, got " + capacityPerEmployee);
        }
        return Math.max(0, (int) Math.ceil(forecast / capacityPerEmployee));
    }
}
