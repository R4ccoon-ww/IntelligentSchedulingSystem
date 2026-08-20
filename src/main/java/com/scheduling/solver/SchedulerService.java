package com.scheduling.solver;

import ai.timefold.solver.core.api.solver.SolverFactory;
import ai.timefold.solver.core.config.solver.SolverConfig;
import ai.timefold.solver.core.config.solver.termination.TerminationConfig;
import com.scheduling.domain.ShiftSlot;

import java.time.Duration;

/**
 * 排班求解服务：封装 {@link SolverFactory} 与固定随机种子，保证可复现。
 */
public class SchedulerService {

    /** 固定随机种子，保证同输入同配置多次求解结果一致。 */
    public static final long DEFAULT_RANDOM_SEED = 0L;

    /** 兜底终止时间，避免不可满足问题永不终止。 */
    private static final Duration FALLBACK_SPENT_LIMIT = Duration.ofSeconds(30);

    private final SolverFactory<Schedule> solverFactory;

    public SchedulerService() {
        this(DEFAULT_RANDOM_SEED);
    }

    public SchedulerService(long randomSeed) {
        SolverConfig solverConfig = new SolverConfig()
                .withSolutionClass(Schedule.class)
                .withEntityClasses(ShiftSlot.class)
                .withConstraintProviderClass(SchedulingConstraintProvider.class)
                .withRandomSeed(randomSeed)
                .withTerminationConfig(new TerminationConfig()
                        .withUnimprovedStepCountLimit(100)
                        .withSpentLimit(FALLBACK_SPENT_LIMIT));
        this.solverFactory = SolverFactory.create(solverConfig);
    }

    /**
     * 求解给定排班问题，返回指派后的方案（不修改入参）。
     */
    public Schedule solve(Schedule problem) {
        return solverFactory.buildSolver().solve(problem);
    }
}
