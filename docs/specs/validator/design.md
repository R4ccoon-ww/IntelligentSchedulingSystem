# validator：技术设计

## 包结构

- `com.scheduling.validator` — 独立校验（与 `com.scheduling.solver` 零依赖）。

## 输入 / 输出

- 输入：已求解的槽位列表（`List<ShiftSlot>`，含员工指派）+ 原始输入（employees/leaves/shifts/rules）。`schedule.json` 的读写由 cli-strategy spec 负责。
- 输出：`Violation` 列表 + `ScoreBreakdown`；写出 `violations.txt` 与打分分解。

## 校验模型

每个硬约束一个独立检查器，各返回 `List<Violation>`：

- `HeadcountChecker`（H1）：未填槽位。
- `SkillChecker`（H2）：指派员工缺槽位技能。
- `OverlapChecker`（H3）：同员工时间重叠槽位（绝对时间）。
- `LeaveChecker`（H4）：请假期间重叠指派（含跨天）。
- `LaborRuleChecker`（H5）：5 条劳动规则。

软约束统计器：`PreferenceScorer`（S1/S2）、`FairnessScorer`（S3）。

## 输出格式

`violations.txt` 每行：

```
[硬] H2 技能覆盖 | 2026-08-24 早班 收银 → E001(缺"收银"技能)
```

打分分解：

```
硬分 = H1×W1 + H2×W2 + H3×W3 + H4×W4 + H5×W5
软分 = S1 + S2 - S3
```

## 关键决策

- 校验器**从零重新实现**约束判断，与 solver 的 ConstraintStreams 完全隔离——保证"约束校验正确性"可信。
- 违规记录结构化（对象），写出层负责格式化，便于测试与后续分析。
- 校验器对 schedule.json 做"不相信输入"式解析（字段缺失即报错）。
