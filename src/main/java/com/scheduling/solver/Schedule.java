package com.scheduling.solver;

import ai.timefold.solver.core.api.domain.solution.PlanningEntityCollectionProperty;
import ai.timefold.solver.core.api.domain.solution.PlanningScore;
import ai.timefold.solver.core.api.domain.solution.PlanningSolution;
import ai.timefold.solver.core.api.domain.solution.ProblemFactCollectionProperty;
import ai.timefold.solver.core.api.domain.solution.ProblemFactProperty;
import ai.timefold.solver.core.api.domain.valuerange.ValueRangeProvider;
import ai.timefold.solver.core.api.score.buildin.hardsoft.HardSoftScore;
import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.ShiftSlot;

import java.time.LocalDate;
import java.util.List;

/**
 * 排班求解方案：一周内所有槽位到员工的指派。
 *
 * <p>问题事实：{@code weekStart}、{@code leaves}、{@code rules}；规划实体集合：{@code slots}；
 * 值域：{@code employees}（可选员工）。</p>
 */
@PlanningSolution
public class Schedule {

    private LocalDate weekStart;
    private List<ShiftSlot> slots;
    private List<Employee> employees;
    private List<Leave> leaves;
    private LaborRules rules;
    private HardSoftScore score;

    public Schedule() {
    }

    public Schedule(LocalDate weekStart, List<ShiftSlot> slots, List<Employee> employees,
                    List<Leave> leaves, LaborRules rules) {
        this.weekStart = weekStart;
        this.slots = slots;
        this.employees = employees;
        this.leaves = leaves;
        this.rules = rules;
    }

    public LocalDate getWeekStart() {
        return weekStart;
    }

    public void setWeekStart(LocalDate weekStart) {
        this.weekStart = weekStart;
    }

    @PlanningEntityCollectionProperty
    public List<ShiftSlot> getSlots() {
        return slots;
    }

    public void setSlots(List<ShiftSlot> slots) {
        this.slots = slots;
    }

    @ValueRangeProvider(id = "employees")
    @ProblemFactCollectionProperty
    public List<Employee> getEmployees() {
        return employees;
    }

    public void setEmployees(List<Employee> employees) {
        this.employees = employees;
    }

    @ProblemFactCollectionProperty
    public List<Leave> getLeaves() {
        return leaves;
    }

    public void setLeaves(List<Leave> leaves) {
        this.leaves = leaves;
    }

    @ProblemFactProperty
    public LaborRules getRules() {
        return rules;
    }

    public void setRules(LaborRules rules) {
        this.rules = rules;
    }

    @PlanningScore
    public HardSoftScore getScore() {
        return score;
    }

    public void setScore(HardSoftScore score) {
        this.score = score;
    }
}
