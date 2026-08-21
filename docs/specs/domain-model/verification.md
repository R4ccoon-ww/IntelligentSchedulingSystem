# domain-model 验证记录（RED→GREEN→REFACTOR）

> 对应 `plan.md` 的 6 个 TDD 切片。命令均在项目根目录执行。本 spec 完成时全量 **9 测试通过**（`./mvnw test`）。

## Slice 1：Employee 解析

- **RED 失败原因**：测试编译失败——`程序包 com.scheduling.domain 不存在`（`Employee`/`EmployeeParser` 尚未创建）。
- **最小 GREEN 改动**：新增 `Employee` record + `EmployeeParser`（Jackson 读 JSON 数组 → 私有 DTO → 映射 record）。
- **Refactor**：无（首个切片）。
- **验证命令**：`./mvnw -Dtest=EmployeeParserTest test`
- **剩余风险**：无。

## Slice 2：Leave 解析（跨天）

- **RED 失败原因**：编译失败（`Leave`/`LeaveParser` 不存在）。
- **最小 GREEN 改动**：新增 `Leave` + `LeaveParser`（`LocalDate.parse` 映射起止日）。同时补上 Slice 1 的 null/缺省测试（`E003` 无 `skills`/`preferredRestDays`）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=LeaveParserTest,EmployeeParserTest test`
- **剩余风险**：无。

## Slice 3：Shift 解析（按技能人数 + 跨午夜）

- **RED 失败原因**：编译失败（`Shift`/`ShiftParser` 不存在）。
- **最小 GREEN 改动**：新增 `Shift` + `ShiftParser`；`crossesMidnight = end.isBefore(start) || end.equals(start)`；`requiredBySkill` null 时 `Map.of()`。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=ShiftParserTest test`
- **剩余风险**：无。

## Slice 4：Traffic CSV 解析

- **RED 失败原因**：编译失败（`TrafficEntry`/`TrafficParser` 不存在）。
- **最小 GREEN 改动**：新增 `TrafficEntry` + `TrafficParser`（commons-csv，`setHeader().setSkipHeaderRecord(true)`）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=TrafficParserTest test`
- **剩余风险**：无。

## Slice 5：LaborRules 解析（含默认值）

- **RED 失败原因**：编译失败（`LaborRules`/`LaborRulesParser` 不存在）。
- **最小 GREEN 改动**：新增 `LaborRules` + `LaborRulesParser`（`key=value` 行；缺省回退默认 8/40/6/11/1；非 `=` 行忽略）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=LaborRulesParserTest test`
- **剩余风险**：非 `key=value` 行静默忽略（Markdown 里标题/空行），拼错键会静默回退默认——fail-fast 仅由 `InputLoader` 保证。

## Slice 6：InputLoader 门面 + fail-fast

- **RED 失败原因**：编译失败（`InputData`/`InputException`/`InputLoader` 不存在）。
- **最小 GREEN 改动**：新增 `InputData`（record）、`InputException extends RuntimeException`、`InputLoader.load(Path)` 组合五个 parser，缺文件/坏格式统一包 `InputException`。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=InputLoaderTest test`
- **剩余风险**：无。

## 汇总

- 全量测试：`./mvnw test` → 9 通过、0 失败。
- 后续修正：术语表 `LaborRule` → `LaborRules` 对齐代码；`ShiftSlot` 澄清为可变类（持有待赋值 `employee`）。
- 输入文件为**假设 schema**，真实数据到位后需重读校准（见 design.md「假设输入格式」）。

## 最终验证小结

- **命令与结果**：切片级 `./mvnw -Dtest=<Parser>Test test` 全绿；全量 `./mvnw test` → 128 通过、0 失败。
- **失败后的修复与复跑**：无测试失败。两处文档级修正（术语表 `LaborRule`→`LaborRules`、`ShiftSlot` 澄清为可变类），不涉及行为。
- **必要的人工验证记录**：无（纯解析层，单测充分；输入 schema 为假设，待真实数据到位后人工核对字段）。
- **未执行项与剩余风险**：真实数据 schema 校准未执行（`备注`、技能二元、跨午夜归属均为假设）。
