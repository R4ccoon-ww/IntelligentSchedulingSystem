# demand-forecast 验证记录（RED→GREEN→REFACTOR）

> 对应 `plan.md` 的 5 个 TDD 切片 + 1 轮审查修复。命令在项目根目录执行。本 spec 完成后全量 **33 测试通过**。

## Slice 1：TrafficForecaster

- **RED 失败原因**：编译失败（`TrafficForecaster` 不存在）。
- **最小 GREEN 改动**：`forecast(traffic, date, bucket)` = 过去 4 个同星期几日期（−7/−14/−21/−28 天）同 bucket 计数均值，缺失按 0。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=TrafficForecasterTest test`
- **剩余风险**：无。

## Slice 2：StaffingCalculator

- **RED 失败原因**：编译失败。
- **最小 GREEN 改动**：`headcount = max(0, ceil(forecast / capacity))`。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=StaffingCalculatorTest test`
- **剩余风险**：无（后补 `capacity<=0` 防御）。

## Slice 3：SkillAllocator

- **RED 失败原因**：编译失败。
- **最小 GREEN 改动**：`count(s)=max(1, round(total·w/Σw))`（`w>0`）；`w==0`→0；`Σw==0`→空。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=SkillAllocatorTest test`
- **剩余风险**：min-1 兜底使 Σcount 可能 ≠ total（见下方修复）。

## Slice 4：SlotGenerator + ShiftSlot

- **RED 失败原因**：编译失败（`SlotGenerator`/`ShiftSlot` 不存在）。
- **最小 GREEN 改动**：`ShiftSlot`（可变类）+ `SlotGenerator.generate`；`startAt=date@start`，跨午夜 `endAt=date+1@end`。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=SlotGeneratorTest test`
- **剩余风险**：`ShiftSlot` 无 `equals/hashCode`（后补）。

## Slice 5：DemandService 门面

- **RED 失败原因**：编译失败。
- **最小 GREEN 改动**：`plan(traffic, shifts, weekStart, capacity)` = 7 天 × 班次 × 覆盖桶求和 → 人数 → 技能拆分 → 生成槽位；`total==0` 时跳过（零客流零槽位）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=DemandServiceTest test`
- **剩余风险**：跨午夜夜班次日尾段近似（见下方）。

## 审查修复（`fix(demand): midnight bucket, skill-split determinism, ShiftSlot identity`）

- **RED 失败原因**：新增回归测试——午夜桶 `"23:00-00:00"` 被解析为 `[1380,0)`，夜班覆盖少算；相同时间重叠漏检。
- **最小 GREEN 改动**：`parseBucket` 把 end==0 归一为 1440；`SkillAllocator` 按技能名排序迭代（确定性）；`ShiftSlot` 补 `equals/hashCode/toString`；`StaffingCalculator` 对 `capacity<=0` 抛异常。
- **Refactor**：无。
- **验证命令**：`./mvnw test`
- **剩余风险**：跨午夜夜班的次日尾段仍按开始日桶近似（待数据校准）；技能拆分 Σcount 可能 > total（min-1 兜底，已用测试钉死）。

## 汇总

- 全量测试：`./mvnw test` → 33 通过、0 失败。
- 关键假设：容量默认 20、同星期几均值预测、技能按 requiredBySkill 配比拆分——均待真实数据校准。

## 最终验证小结

- **命令与结果**：`./mvnw -Dtest=<Forecaster|Staffing|SkillAllocator|SlotGenerator|DemandService>Test test` 全绿；全量 128 通过、0 失败。
- **失败后的修复与复跑**：审查修复一轮（`4b64cdf`）——新增午夜桶/漂移/身份回归测试 RED → 修 `parseBucket` 午夜归一、技能排序确定性、`ShiftSlot` equals/hashCode → 复跑绿。
- **必要的人工验证记录**：无。
- **未执行项与剩余风险**：跨午夜夜班次日尾段近似、capacity=20 假设——待真实数据校准。
