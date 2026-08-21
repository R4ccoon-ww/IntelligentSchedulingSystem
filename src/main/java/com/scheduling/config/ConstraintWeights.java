package com.scheduling.config;

/**
 * 五条硬约束（H1–H5）的共享权重。
 *
 * <p>供求解器（{@code com.scheduling.solver}）与独立校验器（{@code com.scheduling.validator}）
 * 共同引用，避免权重值在两处漂移。权重层级：
 * H3=100000、H4=10000、H2=1000、H1=100、H5=10。</p>
 */
public final class ConstraintWeights {

    private ConstraintWeights() {
    }

    public static final int H1 = 100;
    public static final int H2 = 1000;
    public static final int H3 = 100000;
    public static final int H4 = 10000;
    public static final int H5 = 10;
}
