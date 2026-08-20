# cli-strategy：技术设计

## 包结构

- `com.scheduling.cli` — 入口、策略、报告、输出。

## 主流程（CommandLineRunner）

```
InputLoader → DemandService → Strategy.solve → ScheduleWriter(schedule.json) → ValidatorService(violations.txt) → AnalysisReport
```

## 策略接口

`interface Strategy { Schedule solve(Schedule problem); }`

- `TimefoldStrategy` — 包装 scheduler spec 的 `SchedulerService`（固定 seed）。
- `GreedyStrategy` — 贪心 baseline：
  1. 槽位按**稀缺度**升序（可选员工数越少越先填）。
  2. 每个槽位从可选员工中选"软分贡献最大"者（偏好命中优先，再按均衡），满足硬约束。
  3. 无可用员工则留空（未指派）。
  4. 确定性：无随机，平局按 `employeeId` 定序。

## 输出

- `ScheduleWriter`：写 `schedule.json`，assignments 按 `(date, shiftId, skill, employeeId)` 稳定排序。
- `violations.txt`：复用 validator spec 的 `ValidatorService`。
- `ComparisonReport`：各策略的满足率、硬分、软分、耗时对比表。
- `AnalysisReport`：可满足率、违规清单、优化建议（基于 validator 输出）。

## 关键决策

- 策略以 `Strategy` 接口统一，便于新增策略与"多策略对比"。
- 可复现由三处保证：求解固定 seed、贪心无随机、输出排序稳定。
- 结果分析**复用** validator 的打分分解，不另起炉灶。
