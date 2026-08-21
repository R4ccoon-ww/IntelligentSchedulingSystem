# cli-strategy 验证记录（RED→GREEN→REFACTOR）

> 对应 `plan.md` 的 6 个 TDD 切片 + 1 轮测试补充。本 spec 完成后全量 **121 测试通过**。Slice 4 由子 agent 实现到一半时因 API 余额不足（402）中断，后续由 controller 内联完成。

## Slice 1：Strategy 接口 + GreedyStrategy（baseline）

- **RED 失败原因**：编译失败（`Strategy`/`GreedyStrategy` 不存在）。
- **最小 GREEN 改动**：`Strategy` 接口；`GreedyStrategy`（槽位按稀缺度升序、选 S1 命中最大者、平局按员工 id、无可选留空、增量校验技能/请假/重叠/劳动规则、防御性拷贝）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=GreedyStrategyTest test`
- **剩余风险**：劳动规则/重叠逻辑为手写第 3 份（见汇总）。

## Slice 2：TimefoldStrategy

- **RED 失败原因**：编译失败。
- **最小 GREEN 改动**：`TimefoldStrategy`（包装 `SchedulerService`，组装 `Schedule` 求解后返回槽位）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=TimefoldStrategyTest test`
- **剩余风险**：该测试约 60s（30s 兜底 ×2，严格最优点空转）。

## Slice 3：ScheduleWriter

- **RED 失败原因**：编译失败。
- **最小 GREEN 改动**：`ScheduleWriter`（仅写已指派槽位，字段 date/shiftId/shiftName/start/end/skill/employeeId/employeeName，按 `(date, shiftId, skill, employeeId)` 排序）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=ScheduleWriterTest test`
- **剩余风险**：无。

## Slice 4：CLI 编排

- **RED 失败原因**：编译失败（`SchedulingCli` 不存在）。
- **最小 GREEN 改动**：`SchedulingCli`（`CommandLineRunner` + 可测 `runScheduling`：load→plan→solve→写 schedule.json→validate→写 violations.txt；`--input/--output/--week-start/--capacity/--strategy` 参数）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=SchedulingCliTest test`
- **剩余风险**：`--capacity` 用 `Integer.parseInt` 抛 `NumberFormatException`（与其余 `IllegalArgumentException` 不一致）。

## Slice 5：多策略对比

- **RED 失败原因**：编译失败（`ComparisonReport` 不存在）。
- **最小 GREEN 改动**：`ComparisonReport.compare`（跑 greedy + timefold，产出硬分/软分/满足率/耗时）+ `render`。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=ComparisonReportTest test`
- **剩余风险**：报告 `%.1f%%` 未用 `Locale.ROOT`。

## Slice 6：结果分析 + 可复现

- **RED 失败原因**：编译失败（`AnalysisReport`/`ReproducibilityTest` 不存在）。
- **最小 GREEN 改动**：`AnalysisReport.render`（满足率 + 违规汇总 + 优化建议）；`ReproducibilityTest`（两次 `TimefoldStrategy` 全流水线 → 逐字节一致 `schedule.json`）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=AnalysisReportTest,ReproducibilityTest test`
- **剩余风险**：无。

## 测试补充（`test(cli): cover greedy hard-constraint enforcement`）

- **动机**：审查发现 `GreedyStrategy` 的硬约束逻辑无针对性测试。
- **改动**：补 3 个测试——排除无技能员工（H2）、排除请假员工（H4）、尊重每日工时上限（H5）。
- **验证命令**：`./mvnw -Dtest=GreedyStrategyTest test`
- **剩余风险**：贪心去重（委托 validator checker）仍为 backlog。

## 汇总

- 全量测试：`./mvnw test` → 121 通过、0 失败。
- 端到端冒烟已跑通：样例数据产出 `schedule.json`（11 指派）+ `violations.txt`（41 违规，硬分 3830，与求解器硬分一致）。
- backlog：`GreedyStrategy` 劳动规则/重叠逻辑去重、`%f` Locale、`--capacity` 异常类型、测试 cwd 依赖。

## 最终验证小结

- **命令与结果**：`./mvnw test` → 128 通过、0 失败；行覆盖率 97.0%（JaCoCo）。
- **失败后的修复与复跑**：Slice 4 由子 agent 因 API 余额（402）中断 → controller 内联补完；补贪心硬约束测试（`ecee1ce`）+ CLI 参数解析测试（`e65b478`）→ 复跑绿。
- **必要的人工验证记录**：端到端冒烟——`spring-boot:run` 真实产出 `schedule.json`（11 指派）+ `violations.txt`（41 违规，硬分 3830）。
- **未执行项与剩余风险**：`GreedyStrategy` 劳动规则/重叠逻辑第 3 份实现待去重；`%f` 未用 `Locale.ROOT`；`--capacity` 异常类型不一致。
