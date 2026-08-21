# scheduler 上下文与设计取舍

## 定位

Timefold 求解核心：约束建模 + 打分。引擎选型见 ADR 0001。

## 取舍

### 加权硬分（近似优先级）vs HardMediumSoftScore（严格）

- **为什么**：5 个硬约束层级，`HardMediumSoftScore` 只有 3 级不够；权重 10 倍分离在本规模足够。
- **后果**：极端违规数下可能反转，注释已标明"近似"。

### over-constrained（nullable 变量）+ 未指派惩罚

- **为什么**：人手不足时允许留空，按权重做最小违规。
- **后果**：H1（未指派）是"合法"的硬违规选项，而非程序错误。

### `@PlanningId` 用代理 id 而非业务键

- **为什么**：同班次同技能的 N 个槽位业务字段完全相同，无自然唯一键。
- **后果**：`equals/hashCode` 改为 id-based，业务字段不参与相等性。

### 终止条件 `bestScoreFeasible` → `unimprovedStepCount`

- **为什么**：`bestScoreFeasible` 会停在首个硬可行解、不优化软分；step-count 确定性且优化软分。
- **后果**：严格最优点可能空转到 30s 兜底（仅测试时长）。

### 解释 API 不用

- **为什么**：Timefold 2.0 起解释 API 移入付费版；且 PRD 要求自写校验器。
- **后果**：可解释打分完全由 validator 独立实现。
