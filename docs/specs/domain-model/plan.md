# domain-model 实施计划

> **For agentic workers:** 用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 逐任务执行。步骤用 checkbox（`- [ ]`）跟踪。

**目标：** 解析 5 个输入文件，构建领域模型。

**架构：** 纯数据层，无求解逻辑。不可变 record 实体 + 独立解析器 + 门面加载器。

**技术栈：** Java 17、Spring Boot 3、Jackson、commons-csv、JUnit 5。

---

### Slice 1：Employee 解析

**Files:** 创建 `src/main/java/com/scheduling/domain/Employee.java`、`src/main/java/com/scheduling/io/EmployeeParser.java`；测试 `src/test/java/com/scheduling/io/EmployeeParserTest.java`

- [ ] 写失败测试：给定样例 `employees.json`，解析出 Employee 列表，断言 id/name/skills/preferredShiftTypes/preferredRestDays/notes 齐全。
- [ ] 运行测试，确认失败（类不存在）。
- [ ] 实现 `Employee` record 与 `EmployeeParser`。
- [ ] 运行测试，确认通过。
- [ ] 提交 `feat(domain): parse employees.json`。

### Slice 2：Leave 解析（跨天）

**Files:** 创建 `Leave.java`、`LeaveParser.java`；测试 `LeaveParserTest.java`

- [ ] 写失败测试：跨天请假（start=周一、end=周三）→ Leave 起止日正确。
- [ ] 运行失败。
- [ ] 实现 `Leave` + `LeaveParser`。
- [ ] 运行通过。
- [ ] 提交 `feat(domain): parse leaves.json (cross-day)`。

### Slice 3：Shift 解析（按技能人数 + 跨午夜）

**Files:** 创建 `Shift.java`、`ShiftParser.java`；测试 `ShiftParserTest.java`

- [ ] 写失败测试：早班（08:00–16:00）与夜班（22:00–06:00）→ crossesMidnight 分别为 false/true，requiredBySkill 正确。
- [ ] 运行失败。
- [ ] 实现 `Shift` + `ShiftParser`。
- [ ] 运行通过。
- [ ] 提交 `feat(domain): parse shifts.json (per-skill headcount, cross-midnight)`。

### Slice 4：Traffic CSV 解析

**Files:** 创建 `TrafficEntry.java`、`TrafficParser.java`；测试 `TrafficParserTest.java`

- [ ] 写失败测试：给定样例 CSV（表头 + 4 周数据）→ 按时间桶的条目列表。
- [ ] 运行失败。
- [ ] 实现 `TrafficEntry` + `TrafficParser`。
- [ ] 运行通过。
- [ ] 提交 `feat(domain): parse traffic.csv`。

### Slice 5：LaborRules 解析（含默认值）

**Files:** 创建 `LaborRules.java`、`LaborRulesParser.java`；测试 `LaborRulesParserTest.java`

- [ ] 写失败测试：部分键缺失时回退默认值；完整键时用给定值。
- [ ] 运行失败。
- [ ] 实现 `LaborRules` + `LaborRulesParser`。
- [ ] 运行通过。
- [ ] 提交 `feat(domain): parse labor_rules.md with defaults`。

### Slice 6：门面加载器 + 失败即退出

**Files:** 创建 `InputLoader.java`；测试 `InputLoaderTest.java`

- [ ] 写失败测试：`InputLoader.load(dir)` 返回完整领域模型；缺失文件/坏格式 → 抛 `InputException`。
- [ ] 运行失败。
- [ ] 实现 `InputLoader`（组合各 parser，校验存在性，包一层 `InputException`）。
- [ ] 运行通过。
- [ ] 提交 `feat(domain): InputLoader facade with fail-fast`。
