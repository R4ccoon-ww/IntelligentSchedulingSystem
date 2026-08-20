# scheduler：技术设计

## 包结构

- `com.scheduling.solver` — Timefold 模型与约束。

## Timefold 模型

- `@PlanningSolution` `Schedule`：持有 `weekStart`、`List<ShiftSlot> slots`、`List<Employee> employees`、派生的 `Score`。
- `@PlanningEntity` `ShiftSlot`：`@PlanningVariable`（`nullable=true`）`Employee employee`。
- `@ValueRangeProvider`：`employees` 作为可选员工范围。
- `nullable=true` + 对 null 的惩罚 = over-constrained planning，用于"未指派"（人手不足的最小违规）。

## 约束（ConstraintStreams）

硬约束（`ConstraintWeight` 按优先级层级递减，实现最小违规）：

- H1 人数：`employee == null` 的槽位计违规，权重 W1。
- H2 技能：指派员工不具备槽位技能，权重 W2。
- H3 不重叠：同一员工被派到时间重叠的两个槽位（绝对时间比较），权重 W3。
- H4 请假：员工在槽位日期有跨天请假且时间重叠，权重 W4。
- H5 劳动规则：每日>8h、每周>40h、连续>6 天、班间休息<11h、周休<1 天，权重 W5。

权重层级：`W3 > W4 > W2 > W1 > W5`（对应 H3 > H4 > H2 > H1 > H5，用 100000/10000/1000/100/10 之类量级，保证层级分明）。

软约束：

- S1 偏好班次类型：槽位班次类型 ∈ 员工偏好 → 加分。
- S2 偏好休息日：员工某天无班且该天 ∈ 偏好休息日 → 加分。
- S3 公平/均衡：按员工聚合周工时 → 计算平均 → 对每员工按 |工时−平均| 计罚（两段 `groupBy`）。

## 求解配置

- 固定 `randomSeed`（配置项）保证可复现。
- 打分类型 `HardSoftScore`。

## 关键决策

- 本 spec 只产出"指派结果 + 硬/软总得分"；**逐约束的"可解释打分"由 validator spec 独立实现**（Timefold 2.0 社区版不含解释 API）。
- 跨午夜/跨天判断统一用 `ShiftSlot` 的绝对 `LocalDateTime`。
- 约束用 `ConstraintVerifier` 逐条单测。
