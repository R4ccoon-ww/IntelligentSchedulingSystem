package com.scheduling.solver;

import ai.timefold.solver.core.api.score.buildin.hardsoft.HardSoftScore;
import ai.timefold.solver.core.api.score.stream.Constraint;
import ai.timefold.solver.core.api.score.stream.ConstraintCollectors;
import ai.timefold.solver.core.api.score.stream.ConstraintFactory;
import ai.timefold.solver.core.api.score.stream.ConstraintProvider;
import ai.timefold.solver.core.api.score.stream.Joiners;
import ai.timefold.solver.core.api.score.stream.bi.BiConstraintStream;
import ai.timefold.solver.core.api.score.stream.uni.UniConstraintStream;
import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.ShiftSlot;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * 排班约束提供者：定义硬约束 H1–H5 与软约束 S1–S3。
 *
 * <p>硬约束权重按层级递减（100000/10000/1000/100/10），实现最小违规优先级
 * H3 &gt; H4 &gt; H2 &gt; H1 &gt; H5。</p>
 */
public class SchedulingConstraintProvider implements ConstraintProvider {

    public static final int W_H1_UNASSIGNED = 100;
    public static final int W_H2_SKILL = 1000;
    public static final int W_H3_NO_OVERLAP = 100000;
    public static final int W_H4_LEAVE = 10000;
    public static final int W_H5_LABOR = 10;

    @Override
    public Constraint[] defineConstraints(ConstraintFactory constraintFactory) {
        return new Constraint[]{
                h1Unassigned(constraintFactory),
                h2Skill(constraintFactory),
                h3NoOverlap(constraintFactory),
                h4Leave(constraintFactory),
                h5DailyHours(constraintFactory),
                h5WeeklyHours(constraintFactory),
                h5ConsecutiveDays(constraintFactory),
                h5RestBetweenShifts(constraintFactory),
                h5RestDaysPerWeek(constraintFactory),
                s1PreferredShiftType(constraintFactory),
                s2PreferredRestDay(constraintFactory),
                s3Fairness(constraintFactory),
        };
    }

    /**
     * S1 偏好班次类型：员工被排到偏好的班次类型。
     */
    public Constraint s1PreferredShiftType(ConstraintFactory constraintFactory) {
        return constraintFactory.forEach(ShiftSlot.class)
                .filter(slot -> slot.getEmployee().preferredShiftTypes()
                        .contains(slot.getShift().name()))
                .reward(HardSoftScore.ONE_SOFT, slot -> 1)
                .asConstraint("S1 preferred shift type");
    }

    /**
     * S2 偏好休息日：员工在偏好的休息日确实没有班。
     */
    public Constraint s2PreferredRestDay(ConstraintFactory constraintFactory) {
        return constraintFactory.forEach(Employee.class)
                .join(constraintFactory.forEach(ShiftSlot.class),
                        Joiners.equal(Employee::id, slot -> slot.getEmployee().id()))
                .groupBy(
                        (employee, slot) -> employee,
                        ConstraintCollectors.toSet((employee, slot) -> slot.getDate().getDayOfWeek()))
                .filter((employee, workedDays) -> employee.preferredRestDays().stream()
                        .anyMatch(day -> !workedDays.contains(day)))
                .reward(HardSoftScore.ONE_SOFT,
                        (employee, workedDays) -> (int) employee.preferredRestDays().stream()
                                .filter(day -> !workedDays.contains(day)).count())
                .asConstraint("S2 preferred rest day");
    }

    /**
     * H1 未指派：槽位未安排任何员工。
     */
    public Constraint h1Unassigned(ConstraintFactory constraintFactory) {
        return constraintFactory.forEachIncludingNullVars(ShiftSlot.class)
                .filter(slot -> slot.getEmployee() == null)
                .penalize(HardSoftScore.ONE_HARD, slot -> W_H1_UNASSIGNED)
                .asConstraint("H1 unassigned");
    }

    /**
     * H2 技能：被派员工必须拥有该槽位要求的技能。
     */
    public Constraint h2Skill(ConstraintFactory constraintFactory) {
        return constraintFactory.forEachIncludingNullVars(ShiftSlot.class)
                .filter(slot -> slot.getEmployee() != null
                        && !slot.getEmployee().skills().contains(slot.getSkill()))
                .penalize(HardSoftScore.ONE_HARD, slot -> W_H2_SKILL)
                .asConstraint("H2 skill");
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
                .penalize(HardSoftScore.ONE_HARD, (a, b) -> W_H3_NO_OVERLAP)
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
                .penalize(HardSoftScore.ONE_HARD, (slot, leave) -> W_H4_LEAVE)
                .asConstraint("H4 leave");
    }

    /**
     * H5-1 每日工时：某员工某天工时超过上限。
     */
    public Constraint h5DailyHours(ConstraintFactory constraintFactory) {
        return constraintFactory.forEach(ShiftSlot.class)
                .groupBy(
                        ShiftSlot::getEmployee,
                        ShiftSlot::getDate,
                        ConstraintCollectors.sumDuration(SchedulingConstraintProvider::durationOf))
                .join(constraintFactory.from(LaborRules.class))
                .filter((employee, date, hours, rules) ->
                        hours.compareTo(Duration.ofHours(rules.maxDailyHours())) > 0)
                .penalize(HardSoftScore.ONE_HARD, (employee, date, hours, rules) -> W_H5_LABOR)
                .asConstraint("H5 daily hours");
    }

    /**
     * H5-2 每周工时：某员工一周工时超过上限。
     */
    public Constraint h5WeeklyHours(ConstraintFactory constraintFactory) {
        return constraintFactory.forEach(ShiftSlot.class)
                .groupBy(
                        ShiftSlot::getEmployee,
                        ConstraintCollectors.sumDuration(SchedulingConstraintProvider::durationOf))
                .join(constraintFactory.from(LaborRules.class))
                .filter((employee, hours, rules) ->
                        hours.toMinutes() > rules.maxWeeklyHours() * 60L)
                .penalize(HardSoftScore.ONE_HARD, (employee, hours, rules) -> W_H5_LABOR)
                .asConstraint("H5 weekly hours");
    }

    /**
     * H5-3 连续工作天数：某员工连续工作天数超过上限。
     */
    public Constraint h5ConsecutiveDays(ConstraintFactory constraintFactory) {
        return constraintFactory.forEach(ShiftSlot.class)
                .groupBy(
                        ShiftSlot::getEmployee,
                        ConstraintCollectors.toList(ShiftSlot::getDate))
                .join(constraintFactory.from(LaborRules.class))
                .filter((employee, dates, rules) ->
                        maxConsecutiveDays(dates) > rules.maxConsecutiveDays())
                .penalize(HardSoftScore.ONE_HARD, (employee, dates, rules) -> W_H5_LABOR)
                .asConstraint("H5 consecutive days");
    }

    /**
     * H5-4 班间休息：某员工相邻班次之间休息不足。
     */
    public Constraint h5RestBetweenShifts(ConstraintFactory constraintFactory) {
        return constraintFactory.forEach(ShiftSlot.class)
                .groupBy(
                        ShiftSlot::getEmployee,
                        ConstraintCollectors.toList())
                .join(constraintFactory.from(LaborRules.class))
                .filter((employee, slots, rules) ->
                        hasInsufficientRest(slots, rules.minRestHours()))
                .penalize(HardSoftScore.ONE_HARD, (employee, slots, rules) -> W_H5_LABOR)
                .asConstraint("H5 rest between shifts");
    }

    /**
     * H5-5 每周休息天数：某员工一周休息天数不足。
     */
    public Constraint h5RestDaysPerWeek(ConstraintFactory constraintFactory) {
        return constraintFactory.forEach(ShiftSlot.class)
                .groupBy(
                        ShiftSlot::getEmployee,
                        ConstraintCollectors.countDistinct(ShiftSlot::getDate))
                .join(constraintFactory.from(LaborRules.class))
                .filter((employee, workingDays, rules) ->
                        7 - workingDays < rules.minRestDaysPerWeek())
                .penalize(HardSoftScore.ONE_HARD, (employee, workingDays, rules) -> W_H5_LABOR)
                .asConstraint("H5 rest days per week");
    }

    /**
     * S3 公平：各员工周工时偏离平均值的工时数（两段 groupBy）。
     */
    public Constraint s3Fairness(ConstraintFactory constraintFactory) {
        BiConstraintStream<Employee, Duration> hoursPerEmployee = constraintFactory
                .forEach(ShiftSlot.class)
                .groupBy(ShiftSlot::getEmployee,
                        ConstraintCollectors.sumDuration(SchedulingConstraintProvider::durationOf));

        UniConstraintStream<Duration> average = constraintFactory
                .forEach(ShiftSlot.class)
                .groupBy(ShiftSlot::getEmployee,
                        ConstraintCollectors.sumDuration(SchedulingConstraintProvider::durationOf))
                .groupBy(ConstraintCollectors.averageDuration((employee, hours) -> hours));

        return hoursPerEmployee.join(average)
                .filter((employee, hours, avg) -> !hours.equals(avg))
                .penalize(HardSoftScore.ONE_SOFT, (employee, hours, avg) ->
                        (int) (Math.abs(hours.toMinutes() - avg.toMinutes()) / 60))
                .asConstraint("S3 fairness");
    }

    private static Duration durationOf(ShiftSlot slot) {
        return Duration.between(slot.getStartAt(), slot.getEndAt());
    }

    private static long maxConsecutiveDays(List<LocalDate> dates) {
        List<LocalDate> sorted = dates.stream().distinct().sorted().toList();
        if (sorted.isEmpty()) {
            return 0;
        }
        long maxRun = 1;
        long run = 1;
        for (int i = 1; i < sorted.size(); i++) {
            if (sorted.get(i).equals(sorted.get(i - 1).plusDays(1))) {
                run++;
                maxRun = Math.max(maxRun, run);
            } else {
                run = 1;
            }
        }
        return maxRun;
    }

    private static boolean hasInsufficientRest(List<ShiftSlot> slots, int minRestHours) {
        List<ShiftSlot> sorted = slots.stream()
                .sorted(Comparator.comparing(ShiftSlot::getStartAt))
                .toList();
        for (int i = 0; i + 1 < sorted.size(); i++) {
            ShiftSlot previous = sorted.get(i);
            ShiftSlot next = sorted.get(i + 1);
            Duration rest = Duration.between(previous.getEndAt(), next.getStartAt());
            if (!rest.isNegative() && rest.toMinutes() < minRestHours * 60L) {
                return true;
            }
        }
        return false;
    }
}
