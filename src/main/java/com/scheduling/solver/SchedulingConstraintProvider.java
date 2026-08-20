package com.scheduling.solver;

import ai.timefold.solver.core.api.score.buildin.hardsoft.HardSoftScore;
import ai.timefold.solver.core.api.score.stream.Constraint;
import ai.timefold.solver.core.api.score.stream.ConstraintFactory;
import ai.timefold.solver.core.api.score.stream.ConstraintProvider;
import com.scheduling.domain.ShiftSlot;

/**
 * 排班约束提供者：定义硬约束 H1–H5 与软约束 S1–S3。
 */
public class SchedulingConstraintProvider implements ConstraintProvider {

    @Override
    public Constraint[] defineConstraints(ConstraintFactory constraintFactory) {
        return new Constraint[]{
                h2Skill(constraintFactory),
        };
    }

    /**
     * H2 技能：被派员工必须拥有该槽位要求的技能。
     */
    public Constraint h2Skill(ConstraintFactory constraintFactory) {
        return constraintFactory.forEachIncludingNullVars(ShiftSlot.class)
                .filter(slot -> slot.getEmployee() != null
                        && !slot.getEmployee().skills().contains(slot.getSkill()))
                .penalize(HardSoftScore.ONE_HARD, slot -> 1000)
                .asConstraint("H2 skill");
    }
}
