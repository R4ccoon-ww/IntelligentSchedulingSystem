# cli-strategy 上下文与设计取舍

## 定位

编排入口 + 贪心 baseline + 多策略对比 + 结果分析。

## 取舍

### `Strategy` 中性接口

- **为什么**：贪心与 Timefold 可互替，供多策略对比复用。
- **后果**：`Schedule` 在 `TimefoldStrategy` 内部组装，接口只暴露槽位+员工+请假+规则。

### 贪心复用 validator 的 checker 判定硬约束

- **为什么**：消除第 3 份劳动规则/重叠逻辑，避免与 validator 规则漂移；委托 `SkillChecker`/`OverlapChecker`/`LeaveChecker`/`LaborRuleChecker` 对「候选槽位 + 已指派」做增量判定。
- **后果**：候选判定成本略升（每候选跑 4 个 checker），但贪心只是 baseline，性能可接受。

### `schedule.json` 扁平指派列表

- **为什么**：一岗一槽，一个槽位一条记录最自然；未指派进 `violations.txt`。
- **后果**：跨午夜班次 `date` 记开始日。

### 可复现三件套

- **为什么**：项目要求同输入同配置行为稳定。
- **后果**：求解固定 seed + 贪心无随机 + 输出稳定排序。

### 冒烟样例本身过约束

- **为什么**：仅 2 名可用技能员工 vs 49 槽位，必然不可满足。
- **后果**：硬分非 0 是预期，恰好覆盖"最小违规"验收点。
