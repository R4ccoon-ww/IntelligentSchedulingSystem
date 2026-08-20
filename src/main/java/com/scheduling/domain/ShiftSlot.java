package com.scheduling.domain;

import ai.timefold.solver.core.api.domain.entity.PlanningEntity;
import ai.timefold.solver.core.api.domain.variable.PlanningVariable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 班次槽位（一岗一槽）：排班的原子指派单位。
 *
 * <p>每个槽位恰好绑定一个日期、一个班次、一个技能与绝对起止时间；
 * {@link #employee} 为可变的指派结果，默认 {@code null}（未指派）。</p>
 */
@PlanningEntity
public class ShiftSlot {

    private final LocalDate date;
    private final Shift shift;
    private final String skill;
    private final LocalDateTime startAt;
    private final LocalDateTime endAt;

    @PlanningVariable(valueRangeProviderRefs = "employees", nullable = true)
    private Employee employee;

    /**
     * Timefold 规划实体克隆所需的无参构造；字段随后由克隆器反射覆写。
     */
    protected ShiftSlot() {
        this.date = null;
        this.shift = null;
        this.skill = null;
        this.startAt = null;
        this.endAt = null;
        this.employee = null;
    }

    public ShiftSlot(LocalDate date, Shift shift, String skill, LocalDateTime startAt, LocalDateTime endAt) {
        this.date = date;
        this.shift = shift;
        this.skill = skill;
        this.startAt = startAt;
        this.endAt = endAt;
        this.employee = null;
    }

    public LocalDate getDate() {
        return date;
    }

    public Shift getShift() {
        return shift;
    }

    public String getSkill() {
        return skill;
    }

    public LocalDateTime getStartAt() {
        return startAt;
    }

    public LocalDateTime getEndAt() {
        return endAt;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ShiftSlot other)) {
            return false;
        }
        return date.equals(other.date)
                && shift.equals(other.shift)
                && skill.equals(other.skill)
                && startAt.equals(other.startAt)
                && endAt.equals(other.endAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, shift, skill, startAt, endAt);
    }

    @Override
    public String toString() {
        return "ShiftSlot{" +
                "date=" + date +
                ", shift=" + shift.id() +
                ", skill='" + skill + '\'' +
                ", startAt=" + startAt +
                ", endAt=" + endAt +
                ", employee=" + employee +
                '}';
    }
}
