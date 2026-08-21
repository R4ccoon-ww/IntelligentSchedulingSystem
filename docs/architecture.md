# 系统架构

命令行智能排班系统：读 5 个输入文件 → 需求预测 → 求解 → 输出 `schedule.json` + `violations.txt`。技术栈 Java 21 + Spring Boot 3.4.3 + Timefold Solver 1.32.0。

## 模块分层（包结构）

| 包 | 职责 | 主要类 |
|----|------|--------|
| `com.scheduling.domain` | 领域实体（纯数据，无逻辑） | `Employee`、`Shift`、`ShiftSlot`、`Leave`、`TrafficEntry`、`LaborRules` |
| `com.scheduling.io` | 输入解析 | `InputLoader`、`InputData`、`InputException`、各 `*Parser` |
| `com.scheduling.demand` | 客流预测与槽位生成 | `TrafficForecaster`、`StaffingCalculator`、`SkillAllocator`、`SlotGenerator`、`DemandService` |
| `com.scheduling.solver` | Timefold 求解 | `Schedule`、`SchedulingConstraintProvider`、`SchedulerService` |
| `com.scheduling.validator` | 独立校验与打分 | `ValidatorService`、各 `*Checker`/`*Scorer`、`ScoreBreakdown`、`ViolationWriter` |
| `com.scheduling.cli` | 编排、策略、报告 | `Strategy`、`GreedyStrategy`、`TimefoldStrategy`、`ScheduleWriter`、`SchedulingCli`、`ComparisonReport`、`AnalysisReport` |
| `com.scheduling.config` | 共享常量 | `ConstraintWeights` |

## 依赖关系（单向，无环）

```
cli ──▶ io / demand / solver / validator / config
              │        │         │           │
              └────────┴────▶ domain ◀────────┘
```

- `domain` 无内部依赖（纯数据）。
- `io`/`demand`/`solver`/`validator` 都依赖 `domain`。
- `config` 无依赖，被 `solver` 与 `validator` 共同引用（共享约束权重）。
- **`validator` 不依赖 `solver`**（项目宪法：校验器独立于求解器）。
- 外部依赖：Timefold Solver（仅 `solver` 使用）、Jackson、commons-csv。

## 核心链路（数据流）

```
employees/leaves/shifts/traffic/labor_rules(.json/.csv/.md)
        │  InputLoader.load(dir)
        ▼
     InputData
        │  DemandService.plan(traffic, shifts, weekStart, capacity)
        ▼
   List<ShiftSlot>（未指派，一岗一槽）
        │  Strategy.solve(slots, employees, leaves, rules)
        ├── GreedyStrategy（贪心 baseline，确定性）
        └── TimefoldStrategy（包装 SchedulerService，固定 seed）
        ▼
   List<ShiftSlot>（已指派）
        ├── ScheduleWriter ──▶ schedule.json（仅已指派槽位，稳定排序）
        └── ValidatorService.validate ──▶ ValidationReport ──▶ ViolationWriter ──▶ violations.txt（违规 + 打分分解）
```

## 关键设计

- **指派单位**：`ShiftSlot`（一岗一槽），班次需 N 人则拆 N 个槽位，每槽恰好 1 人。
- **约束**：硬 H1–H5、软 S1–S3，权重见 `constraints.md`；最小违规靠硬权重层级（H3>H4>H2>H1>H5）。
- **打分**：`HardSoftScore`；求解器与独立校验器各自实现同一套约束，结果应一致。
- **可复现**：求解固定 `randomSeed=0` + 贪心无随机 + 输出稳定排序。
