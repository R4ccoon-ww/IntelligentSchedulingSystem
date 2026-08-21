# validator 上下文与设计取舍

## 定位

独立校验器 + 打分分解。宪法要求：不引用 `com.scheduling.solver`。

## 取舍

### 完全独立重实现

- **为什么**：CLAUDE.md 宪法"校验器独立于求解器"——否则"约束校验正确性"不可信。
- **后果**：与 solver 逐条语义一致但两份实现；规则变更需同步（已抽 `ConstraintWeights` 缓解权重漂移）。

### 输入用内存槽位，而非读 `schedule.json`

- **为什么**：避免 JSON 往返，且 spec 4 先于 spec 5，不能依赖其 `ScheduleWriter`。
- **后果**：`schedule.json` 读写归 cli-strategy。

### 权重抽共享常量

- **为什么**：权重在 solver/validator 两处重复会静默漂移。
- **后果**：引入 `com.scheduling.config.ConstraintWeights`，两包同引用。

### S2/S3 与 solver 一致地忽略零班员工

- **为什么**：校验必须与求解器语义一致（否则打分解不一致）。
- **后果**：零班员工的偏好/公平未计入，属已知 Minor。
