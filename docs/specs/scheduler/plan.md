# scheduler 实施计划

> **For agentic workers:** 用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 逐任务执行。步骤用 checkbox（`- [ ]`）跟踪。

**目标：** 用 Timefold 求解排班，产出满足硬约束、优化软约束的指派。

**架构：** @PlanningSolution + @PlanningEntity + ConstraintStreams；硬/软双级打分。

**技术栈：** Java 17、Spring Boot 3、Timefold Solver 社区版、JUnit 5。

---

### Slice 1：工程接入 Timefold + 最小骨架

**Files:** 修改 `pom.xml`（引入 timefold-solver）；创建 `Schedule.java`、`ShiftSlot`（加 `employee` 变量）；测试 `ScheduleSolveTest.java`

- [ ] 写失败测试：空/最小输入能构建 `Schedule` 并求解，返回一个解。
- [ ] 运行失败。
- [ ] 实现 @PlanningSolution/@PlanningEntity/@ValueRangeProvider 骨架。
- [ ] 运行通过。
- [ ] 提交 `feat(solver): Timefold skeleton`。

### Slice 2：H2 技能约束

**Files:** 创建 `SchedulingConstraintProvider.java`；测试 `SkillConstraintTest.java`（用 ConstraintVerifier）

- [ ] 写失败测试：派错技能 → hard 违规；派对技能 → 0。
- [ ] 运行失败。
- [ ] 实现 H2 约束。
- [ ] 运行通过。
- [ ] 提交 `feat(solver): H2 skill constraint`。

### Slice 3：H3 不重叠约束

**Files:** 测试 `NoOverlapConstraintTest.java`

- [ ] 写失败测试：同员工两个时间重叠槽位（含跨午夜）→ hard 违规。
- [ ] 运行失败。
- [ ] 实现 H3 约束（绝对时间比较）。
- [ ] 运行通过。
- [ ] 提交 `feat(solver): H3 no-overlap constraint`。

### Slice 4：H4 请假约束

**Files:** 测试 `LeaveConstraintTest.java`

- [ ] 写失败测试：员工请假期间被派到重叠槽位 → hard 违规；跨天请假覆盖正确。
- [ ] 运行失败。
- [ ] 实现 H4 约束。
- [ ] 运行通过。
- [ ] 提交 `feat(solver): H4 leave constraint`。

### Slice 5：H5 劳动规则约束（5 条）

**Files:** 测试 `LaborRuleConstraintTest.java`

- [ ] 写失败测试：每日超 8h、每周超 40h、连续>6 天、班间休息<11h、周休<1 天各自触发 hard 违规。
- [ ] 运行失败。
- [ ] 实现 H5 约束（5 条）。
- [ ] 运行通过。
- [ ] 提交 `feat(solver): H5 labor-rule constraints`。

### Slice 6：H1 未指派 + 最小违规权重

**Files:** 测试 `UnassignedConstraintTest.java`

- [ ] 写失败测试：`employee==null` → hard 违规；并验证 H3>H4>H2>H1>H5 权重层级。
- [ ] 运行失败。
- [ ] 实现 H1 约束 + 配置各约束权重层级。
- [ ] 运行通过。
- [ ] 提交 `feat(solver): H1 unassigned + priority weights`。

### Slice 7：S1/S2 偏好软约束

**Files:** 测试 `PreferenceConstraintTest.java`

- [ ] 写失败测试：命中偏好班次类型/休息日 → soft 加分。
- [ ] 运行失败。
- [ ] 实现 S1、S2 约束。
- [ ] 运行通过。
- [ ] 提交 `feat(solver): S1/S2 preference soft constraints`。

### Slice 8：S3 公平软约束

**Files:** 测试 `FairnessConstraintTest.java`

- [ ] 写失败测试：工时严重不均 → soft 罚分；均衡 → 0。
- [ ] 运行失败。
- [ ] 实现 S3（两段 groupBy）。
- [ ] 运行通过。
- [ ] 提交 `feat(solver): S3 fairness soft constraint`。

### Slice 9：端到端可行解 + 可复现

**Files:** 测试 `SchedulerEndToEndTest.java`；创建 `SchedulerService.java`

- [ ] 写失败测试：给定样例 → 硬分=0 的解；同输入两次求解结果一致（固定 seed）。
- [ ] 运行失败。
- [ ] 实现 `SchedulerService`（封装求解配置与 seed）。
- [ ] 运行通过。
- [ ] 提交 `feat(solver): SchedulerService end-to-end`。
