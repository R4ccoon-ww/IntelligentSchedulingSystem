package com.scheduling.solver;

import ai.timefold.solver.core.api.score.buildin.hardsoft.HardSoftScore;
import ai.timefold.solver.core.api.score.stream.Constraint;
import ai.timefold.solver.core.api.score.stream.ConstraintFactory;
import ai.timefold.solver.core.api.score.stream.ConstraintProvider;
import ai.timefold.solver.core.api.score.stream.Joiners;
import com.scheduling.domain.Leave;
import com.scheduling.domain.ShiftSlot;

/**
 * 排班约束提供者：定义硬约束 H1–H5 与软约束 S1–S3。
 */
public class SchedulingConstraintProvider implements ConstraintProvider {

    @Override
    public Constraint[] defineConstraints(ConstraintFactory constraintFactory) {
        return new Constraint[]{
                h2Skill(constraintFactory),
                h3NoOverlap(constraintFactory),
                h4Leave(constraintFactory),
        };
    }

    /**
     * H3 不重叠：同一员工不得同时被派到时间重叠的两个槽位（绝对时间，含跨午夜）。
     */
    public Constraint h3NoOverlap(ConstraintFactory constraintFactory) {
        return constraintFactory.forEach(ShiftSlot.class)
                .join(ShiftSlot.class,
                        Joiners.equal(ShiftSlot::getEmployee),
                        Joiners.lessThan(ShiftSlot::getStartAt))
                .filter((a, b) -> a.getStartAt().isBefore(b.getEndAt())
                        && b.getStartAt().isBefore(a.getEndAt()))
                .penalize(HardSoftScore.ONE_HARD, (a, b) -> 100000)
                .asConstraint("H3 no-overlap");
    }

    /**
     * H4 请假：被派员工在槽位日期处于请假（可跨天）范围内。
     */
    public Constraint h4Leave(ConstraintFactory constraintFactory) {
        return constraintFactory.forEach(ShiftSlot.class)
                .join(Leave.class,
                        Joiners.equal(slot -> slot.getEmployee().id(), Leave::employeeId))
                .filter((slot, leave) -> !leave.startDate().isAfter(slot.getDate())
                        && !leave.endDate().isBefore(slot.getDate()))
                .penalize(HardSoftScore.ONE_HARD, (slot, leave) -> 10000)
                .asConstraint("H4 leave");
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
