# demand-forecast：技术设计

## 包结构

- `com.scheduling.demand` — 预测、人数换算、槽位生成。

## 流程

```
Traffic（4 周） ──①预测──> 下周各时间桶客流 ──②人数换算──> 每班次实例总人数 ──③按技能拆分──> 每技能人数 ──④生成──> List<ShiftSlot>
```

## 算法（初始假设，纯函数、无随机）

1. **预测**：对下周日期 d 的时间桶 b，`forecast(d,b) = avg(过去4周中与 d 同星期几的每一天的 b 时段客流)`。
2. **班次实例客流**：班次实例 = (日期, 班次)。其客流 = 班次时间窗所覆盖时间桶的预测客流之和。
3. **总人数**：`total = ceil(班次实例客流 / capacityPerEmployee)`，`capacityPerEmployee` 为配置项。
4. **按技能拆分**：`requiredBySkill` 给出配比。`count(s) = round(total × requiredBySkill[s] / Σ requiredBySkill)`；若某技能配比 > 0 但 count 为 0，则至少 1（保证技能覆盖不丢）。
5. **生成槽位**：对每个 (日期, 班次, 技能) 且 count>0，生成 count 个 `ShiftSlot(date, shift, skill, startAt, endAt)`；`startAt/endAt` 为班次在该日期的绝对 `LocalDateTime`（跨午夜归属开始日）。

## 关键决策

- 全流程为纯函数，无随机 → 天然可复现。
- 容量与配比规则做成配置，便于客流敏感性测试与后续校准。
- 预测/换算/拆分/生成分层独立，便于单测。
