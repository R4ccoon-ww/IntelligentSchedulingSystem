# 测试策略

测试框架：JUnit 5 + AssertJ（`spring-boot-starter-test`）。当前全量 **121 测试**，`./mvnw test` 全绿。

## 分层

| 层级 | 位置 | 内容 | 示例 |
|------|------|------|------|
| 单元 | `src/test/java/com/scheduling/io` | 各 parser 的字段/边界 | `EmployeeParserTest`、`ShiftParserTest`（跨午夜） |
| 单元 | `src/test/java/com/scheduling/demand` | 预测/换算/拆分/生成 | `TrafficForecasterTest`、`SkillAllocatorTest` |
| 单元（约束） | `src/test/java/com/scheduling/solver` | 用 `ConstraintVerifier` 逐约束 | `NoOverlapConstraintTest`（含相同时间、跨午夜）、`LaborRuleConstraintTest` |
| 单元 | `src/test/java/com/scheduling/validator` | 各 checker/scorer | `OverlapCheckerTest`、`ScoreBreakdownTest` |
| 集成 | `src/test/java/com/scheduling/...` | 门面/端到端组件 | `DemandServiceTest`、`SchedulerEndToEndTest`、`ValidatorServiceTest`、`SchedulingCliTest`（全流水线） |
| E2E | `ReproducibilityTest` + 冒烟 | 两次运行逐字节一致 + CLI 真实产出 | `ReproducibilityTest` |

## 关键约定

1. **TDD**：按 `docs/specs/<spec>/plan.md` 的切片，红→绿→重构→提交；记录见各 `verification.md`。
2. **求解器约束用 `ConstraintVerifier` 逐条单测**，不依赖完整求解过程。
3. **校验器与求解器双向一致**：validator 的每个 checker 语义与 `SchedulingConstraintProvider` 逐条对应（独立实现，交叉验证）。
4. **可复现**：`ReproducibilityTest` 断言两次 `TimefoldStrategy` 全流水线产出逐字节一致的 `schedule.json`。

## 必覆盖的边界场景

- 跨午夜班次（时间重叠、绝对时间归属）。
- 跨天请假（日期范围含端点）。
- 人手不足 / 技能不足（未指派、最小违规优先级）。
- 零客流（零槽位）。
- 相同起止时间的重叠槽位（`@PlanningId` 唯一性）。
- 劳动规则五条各自的超限与临界。

## 覆盖率目标

- **核心逻辑（demand / solver / validator）行覆盖率 ≥ 80%** 为目标。
- 当前**尚未接入覆盖率工具**（JaCoCo 未配置）；接入后可加 `jacoco-maven-plugin` 并以 `./mvnw jacoco:report` 产出报告。

## 运行命令

```bash
./mvnw test                          # 全量
./mvnw -Dtest=NoOverlapConstraintTest test   # 单类
./mvnw -Dtest=*CheckerTest test      # 通配（validator 的 checker 集合）
```
