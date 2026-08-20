# validator 实施计划

> **For agentic workers:** 用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 逐任务执行。步骤用 checkbox（`- [ ]`）跟踪。

**目标：** 独立校验排班结果，产出 violations.txt 与打分分解。

**架构：** 每个约束一个独立检查器，与 solver 零依赖。

**技术栈：** Java 17、JUnit 5。

---

### Slice 1：H1 人数检查

**Files:** 创建 `HeadcountChecker.java`；测试 `HeadcountCheckerTest.java`

- [ ] 写失败测试：给定含未填槽位的结果 → 报告 H1 违规；全填 → 0 条。
- [ ] 运行失败。
- [ ] 实现 `HeadcountChecker`。
- [ ] 运行通过。
- [ ] 提交 `feat(validator): H1 headcount checker`。

### Slice 2：H2 技能检查

**Files:** 创建 `SkillChecker.java`；测试 `SkillCheckerTest.java`

- [ ] 写失败测试：派错技能 → H2 违规；派对 → 0。
- [ ] 运行失败。
- [ ] 实现 `SkillChecker`。
- [ ] 运行通过。
- [ ] 提交 `feat(validator): H2 skill checker`。

### Slice 3：H3 不重叠检查

**Files:** 创建 `OverlapChecker.java`；测试 `OverlapCheckerTest.java`

- [ ] 写失败测试：同员工两个重叠槽位（含跨午夜）→ H3 违规。
- [ ] 运行失败。
- [ ] 实现 `OverlapChecker`。
- [ ] 运行通过。
- [ ] 提交 `feat(validator): H3 overlap checker`。

### Slice 4：H4 请假检查

**Files:** 创建 `LeaveChecker.java`；测试 `LeaveCheckerTest.java`

- [ ] 写失败测试：请假期间重叠指派（含跨天）→ H4 违规。
- [ ] 运行失败。
- [ ] 实现 `LeaveChecker`。
- [ ] 运行通过。
- [ ] 提交 `feat(validator): H4 leave checker`。

### Slice 5：H5 劳动规则检查

**Files:** 创建 `LaborRuleChecker.java`；测试 `LaborRuleCheckerTest.java`

- [ ] 写失败测试：每日/每周工时、连续天数、班间休息、周休各自触发 H5 违规。
- [ ] 运行失败。
- [ ] 实现 `LaborRuleChecker`。
- [ ] 运行通过。
- [ ] 提交 `feat(validator): H5 labor-rule checker`。

### Slice 6：软约束统计 + 打分分解

**Files:** 创建 `PreferenceScorer.java`、`FairnessScorer.java`、`ScoreBreakdown.java`；测试 `ScoreBreakdownTest.java`

- [ ] 写失败测试：给定结果 → 正确硬分/软分分解（S1/S2/S3 各自可列出）。
- [ ] 运行失败。
- [ ] 实现各 scorer + `ScoreBreakdown`。
- [ ] 运行通过。
- [ ] 提交 `feat(validator): score breakdown`。

### Slice 7：violations.txt + 打分输出

**Files:** 创建 `ValidatorService.java`、`ViolationWriter.java`；测试 `ValidatorServiceTest.java`

- [ ] 写失败测试：`ValidatorService.validate(...)` 产出 `violations.txt` 与打分文本，格式符合设计。
- [ ] 运行失败。
- [ ] 实现 `ValidatorService` + `ViolationWriter`。
- [ ] 运行通过。
- [ ] 提交 `feat(validator): ValidatorService output`。
