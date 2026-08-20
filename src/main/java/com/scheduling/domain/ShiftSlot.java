package com.scheduling.domain;

import ai.timefold.solver.core.api.domain.entity.PlanningEntity;
import ai.timefold.solver.core.api.domain.lookup.PlanningId;
import ai.timefold.solver.core.api.domain.variable.PlanningVariable;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 班次槽位（一岗一槽）：排班的原子指派单位。
 *
 * <p>每个槽位恰好绑定一个日期、一个班次、一个技能与绝对起止时间；
 * {@link #employee} 为可变的指派结果，默认 {@code null}（未指派）。</p>
 *
 * <p>{@link #id} 是槽位的唯一实体标识：同一 (日期, 班次, 技能) 需求人数大于 1 时会产生多个
 * 起止时间完全相同的槽位，仅靠业务字段无法区分，因此用递增 id 作为 {@link PlanningId}。</p>
 */
@PlanningEntity
public class ShiftSlot {

    @PlanningId
    private final long id;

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
        this.id = 0L;
        this.date = null;
        this.shift = null;
        this.skill = null;
        this.startAt = null;
        this.endAt = null;
        this.employee = null;
    }

    public ShiftSlot(long id, LocalDate date, Shift shift, String skill, LocalDateTime startAt, LocalDateTime endAt) {
        this.id = id;
        this.date = date;
        this.shift = shift;
        this.skill = skill;
        this.startAt = startAt;
        this.endAt = endAt;
        this.employee = null;
    }

    public long getId() {
        return id;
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
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    @Override
    public String toString() {
        return "ShiftSlot{" +
                "id=" + id +
                ", date=" + date +
                ", shift=" + shift.id() +
                ", skill='" + skill + '\'' +
                ", startAt=" + startAt +
                ", endAt=" + endAt +
                ", employee=" + employee +
                '}';
    }
}
