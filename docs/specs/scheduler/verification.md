# scheduler 验证记录（RED→GREEN→REFACTOR）

> 对应 `plan.md` 的 9 个 TDD 切片 + 2 轮审查修复。Timefold Solver 1.32.0。约束单测用 `ConstraintVerifier`。本 spec 完成后全量 **68 测试通过**。

## Slice 1：Timefold 骨架

- **RED 失败原因**：编译失败（`Schedule`/依赖未引入）。
- **最小 GREEN 改动**：`pom.xml` 引入 `timefold-solver-spring-boot-starter` 1.32.0；`Schedule`（@PlanningSolution）+ `ShiftSlot`（@PlanningEntity/@PlanningVariable nullable）+ 空 `ConstraintProvider`。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=ScheduleSolveTest test`
- **剩余风险**：`ShiftSlot` 需补无参构造（Timefold `FieldAccessingSolutionCloner` 硬性要求）。

## Slice 2：H2 技能约束

- **RED 失败原因**：`ConstraintVerifier` 断言失败——派错技能的指派未产生 hard 违规。
- **最小 GREEN 改动**：`h2Skill` 约束（weight 1000，员工缺槽位技能即罚）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=SkillConstraintTest test`
- **剩余风险**：无。

## Slice 3：H3 不重叠约束

- **RED 失败原因**：断言失败——同员工时间重叠槽位未罚 hard。
- **最小 GREEN 改动**：`h3NoOverlap`（`forEachUniquePair` + 重叠过滤，weight 100000）。
- **Refactor**：无（当时用 `Joiners.lessThan(startAt)` 兜底去重）。
- **验证命令**：`./mvnw -Dtest=NoOverlapConstraintTest test`
- **剩余风险**：**相同起止时间的重叠被漏检**（`ShiftSlot` 缺 `@PlanningId`）——见下方修复。

## Slice 4：H4 请假约束

- **RED 失败原因**：断言失败——请假期间指派未罚 hard。
- **最小 GREEN 改动**：`h4Leave`（join `Leave` 于 employeeId + 日期范围，weight 10000）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=LeaveConstraintTest test`
- **剩余风险**：无。

## Slice 5：H5 劳动规则约束

- **RED 失败原因**：断言失败——5 条劳动规则各自超限未罚 hard。
- **最小 GREEN 改动**：`h5DailyHours`/`h5WeeklyHours`/`h5ConsecutiveDays`/`h5RestBetweenShifts`/`h5RestDaysPerWeek`（weight 10）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=LaborRuleConstraintTest test`
- **剩余风险**：rest-between 按员工布尔粒度（每人至多罚一次），非逐对。

## Slice 6：H1 未指派 + 优先级权重

- **RED 失败原因**：断言失败——`employee==null` 未罚 hard；权重层级未定义。
- **最小 GREEN 改动**：`h1Unassigned`（weight 100）+ 权重抽为命名常量，保证 H3>H4>H2>H1>H5。
- **Refactor**：权重从魔法数抽为常量。
- **验证命令**：`./mvnw -Dtest=UnassignedConstraintTest test`
- **剩余风险**：加权硬分是**近似**优先级，非严格字典序（已改注释说明）。

## Slice 7：S1/S2 偏好软约束

- **RED 失败原因**：断言失败——偏好命中未 reward soft。
- **最小 GREEN 改动**：`s1PreferredShiftType`（+1）、`s2PreferredRestDay`（+1）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=PreferenceConstraintTest test`
- **剩余风险**：S2 不计零班员工（inner join）。

## Slice 8：S3 公平软约束

- **RED 失败原因**：断言失败——工时偏差未罚 soft。
- **最小 GREEN 改动**：`s3Fairness`（两段 `groupBy`：按员工工时→均值→`|工时−均值|/60`）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=FairnessConstraintTest test`
- **剩余风险**：零班员工不计入均值。

## Slice 9：SchedulerService 端到端

- **RED 失败原因**：`SchedulerService` 不存在。
- **最小 GREEN 改动**：`SchedulerService` 包 `SolverFactory` + `withRandomSeed(0)` + 兜底终止。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=SchedulerEndToEndTest test`
- **剩余风险**：见下方终止条件修复。

## 审查修复 1（`fix(solver): unique ShiftSlot @PlanningId`）

- **RED 失败原因**：回归测试 `identicalSlotsForSameEmployeePenalizeHard` 失败——相同起止时间两槽指派同一人未被罚。
- **最小 GREEN 改动**：`ShiftSlot` 加唯一 `@PlanningId id`（`equals/hashCode` 改基于 id）；`SlotGenerator` 分配唯一 id；H3 改用 `forEachUniquePair + Joiners.equal(getEmployee)`。
- **Refactor**：`equals/hashCode` 从字段比较改为 id 比较。
- **验证命令**：`./mvnw -Dtest=NoOverlapConstraintTest test`
- **剩余风险**：id 计数器按 `SlotGenerator` 实例重启（同一 Schedule 内唯一即可）。

## 审查修复 2（`fix(solver): optimize soft constraints, ...`）

- **RED 失败原因**：新增测试 `optimizesSoftPreferencesInsteadOfStoppingAtFirstFeasibleSolution` 失败——`bestScoreFeasible(true)` 使求解器停在首个硬可行解，软分恒不优化。
- **最小 GREEN 改动**：`withBestScoreFeasible(true)` → `withUnimprovedStepCountLimit(100)`（确定性、优化软分）；改优先级注释；`forEachIncludingNullVars` → `forEachIncludingUnassigned`。
- **Refactor**：无。
- **验证命令**：`./mvnw test`
- **剩余风险**：Late Acceptance 在严格最优点无等分移动时空转到 30s 兜底（测试时长，非正确性）。

## 汇总

- 全量测试：`./mvnw test` → 68 通过、0 失败。
- 关键事实：Timefold 1.32.0 社区版；解释性 API 不用（打分由 validator 独立实现）。

## 最终验证小结

- **命令与结果**：约束用 `ConstraintVerifier` 逐条；全量 128 通过、0 失败。
- **失败后的修复与复跑**：两轮审查修复——①`db48313` 相同时间重叠漏检（加 `@PlanningId`）②`973788e` 软约束被 `bestScoreFeasible` 关死（改 step-count 终止）——各以回归测试 RED → 修复 → 复跑绿。
- **必要的人工验证记录**：冒烟对照——求解器硬分（−3830）与独立校验器硬分（3830）逐位一致。
- **未执行项与剩余风险**：加权硬分非严格字典序（近似）；S2/S3 不计零班员工；Late Acceptance 严格最优点空转（测试时长）。
