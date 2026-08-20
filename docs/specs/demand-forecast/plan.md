# demand-forecast 实施计划

> **For agentic workers:** 用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 逐任务执行。步骤用 checkbox（`- [ ]`）跟踪。

**目标：** 客流 → 预测下周需求 → 生成 ShiftSlot。

**架构：** 纯函数流水线：预测 → 换算 → 按技能拆分 → 生成槽位。

**技术栈：** Java 17、JUnit 5。

---

### Slice 1：预测函数（同星期几平均）

**Files:** 创建 `com/scheduling/demand/TrafficForecaster.java`；测试 `TrafficForecasterTest.java`

- [ ] 写失败测试：给定 4 周流量，下周周一某时间桶预测值 = 过去 4 个周一同时段平均值。
- [ ] 运行失败。
- [ ] 实现 `TrafficForecaster`。
- [ ] 运行通过。
- [ ] 提交 `feat(demand): weekly-average forecaster`。

### Slice 2：人数换算（客流 → 总人数）

**Files:** 创建 `StaffingCalculator.java`；测试 `StaffingCalculatorTest.java`

- [ ] 写失败测试：`ceil(客流/容量)`；客流 0 → 0 人；客流与容量边界正确。
- [ ] 运行失败。
- [ ] 实现 `StaffingCalculator`。
- [ ] 运行通过。
- [ ] 提交 `feat(demand): staffing calculator`。

### Slice 3：按技能拆分人数

**Files:** 创建 `SkillAllocator.java`；测试 `SkillAllocatorTest.java`

- [ ] 写失败测试：给定 total 与 requiredBySkill 配比 → 各技能人数；配比>0 但 round 为 0 时至少 1。
- [ ] 运行失败。
- [ ] 实现 `SkillAllocator`。
- [ ] 运行通过。
- [ ] 提交 `feat(demand): skill allocation`。

### Slice 4：生成 ShiftSlot（一岗一槽）

**Files:** 创建 `SlotGenerator.java`；测试 `SlotGeneratorTest.java`

- [ ] 写失败测试：给定 (日期, 班次, 技能, 人数 k) → k 个槽位，字段正确；跨午夜班次 startAt/endAt 绝对时间正确。
- [ ] 运行失败。
- [ ] 实现 `SlotGenerator`。
- [ ] 运行通过。
- [ ] 提交 `feat(demand): slot generator`。

### Slice 5：门面 + 确定性与敏感性

**Files:** 创建 `DemandService.java`；测试 `DemandServiceTest.java`

- [ ] 写失败测试：`DemandService.plan(traffic, shifts)` 返回槽位列表；同输入两次结果一致；客流 +20% → 槽位数单调不减。
- [ ] 运行失败。
- [ ] 实现 `DemandService`（组合 1–4）。
- [ ] 运行通过。
- [ ] 提交 `feat(demand): DemandService facade`。
