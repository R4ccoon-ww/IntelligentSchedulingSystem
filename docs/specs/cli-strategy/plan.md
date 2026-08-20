# cli-strategy 实施计划

> **For agentic workers:** 用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 逐任务执行。步骤用 checkbox（`- [ ]`）跟踪。

**目标：** CLI 编排、贪心 baseline、多策略对比、结果分析、可复现输出。

**架构：** 统一 `Strategy` 接口；CommandLineRunner 编排；输出/报告分层。

**技术栈：** Java 17、Spring Boot 3、JUnit 5。

---

### Slice 1：策略接口 + 贪心 baseline

**Files:** 创建 `Strategy.java`、`GreedyStrategy.java`；测试 `GreedyStrategyTest.java`

- [ ] 写失败测试：给定小规模问题 → 贪心产出满足硬约束的解（硬分=0）；无可用员工时留空。
- [ ] 运行失败。
- [ ] 实现 `Strategy` 接口与 `GreedyStrategy`。
- [ ] 运行通过。
- [ ] 提交 `feat(cli): Strategy interface + greedy baseline`。

### Slice 2：TimefoldStrategy 包装

**Files:** 创建 `TimefoldStrategy.java`；测试 `TimefoldStrategyTest.java`

- [ ] 写失败测试：包装 `SchedulerService`，同输入两次求解结果一致。
- [ ] 运行失败。
- [ ] 实现 `TimefoldStrategy`。
- [ ] 运行通过。
- [ ] 提交 `feat(cli): TimefoldStrategy`。

### Slice 3：ScheduleWriter（schedule.json 排序稳定）

**Files:** 创建 `ScheduleWriter.java`；测试 `ScheduleWriterTest.java`

- [ ] 写失败测试：输出 assignments 按 (date, shiftId, skill, employeeId) 排序；结构符合设计。
- [ ] 运行失败。
- [ ] 实现 `ScheduleWriter`。
- [ ] 运行通过。
- [ ] 提交 `feat(cli): ScheduleWriter`。

### Slice 4：CLI 编排

**Files:** 创建 `SchedulingCli.java`（CommandLineRunner）；测试 `SchedulingCliTest.java`

- [ ] 写失败测试：完整流水线跑通，产出 schedule.json 与 violations.txt。
- [ ] 运行失败。
- [ ] 实现 `SchedulingCli`。
- [ ] 运行通过。
- [ ] 提交 `feat(cli): CLI orchestration`。

### Slice 5：多策略对比报告

**Files:** 创建 `ComparisonReport.java`；测试 `ComparisonReportTest.java`

- [ ] 写失败测试：跑 Timefold + 贪心 → 报告含满足率/硬分/软分/耗时。
- [ ] 运行失败。
- [ ] 实现 `ComparisonReport`。
- [ ] 运行通过。
- [ ] 提交 `feat(cli): multi-strategy comparison`。

### Slice 6：结果分析 + 可复现端到端

**Files:** 创建 `AnalysisReport.java`；测试 `ReproducibilityTest.java`

- [ ] 写失败测试：两次完整运行 `schedule.json` 逐字节一致；分析报告含满足率/违规/建议。
- [ ] 运行失败。
- [ ] 实现 `AnalysisReport`，收敛可复现。
- [ ] 运行通过。
- [ ] 提交 `feat(cli): analysis + reproducibility`。
