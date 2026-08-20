# Specs 索引

智能排班系统按数据流拆分为 5 个子系统，每个一个 spec，按依赖顺序实现。

| # | spec | 内容 | 目录 |
|---|------|------|------|
| 1 | domain-model | 数据模型与输入解析 | [domain-model](./domain-model/) |
| 2 | demand-forecast | 客流预测与班次人数 | [demand-forecast](./demand-forecast/) |
| 3 | scheduler | 排班求解器 | [scheduler](./scheduler/) |
| 4 | validator | 独立校验器与打分 | [validator](./validator/) |
| 5 | cli-strategy | CLI 编排、多策略对比与结果分析 | [cli-strategy](./cli-strategy/) |

## 依赖顺序

```
domain-model → demand-forecast → scheduler → validator → cli-strategy
```

## 每个 spec 的目录结构

- `requirement.md` — 需求与验收标准（EARS）
- `design.md` — 技术设计
- `plan.md` — 分步实施计划（TDD 切片）
- `tasks.md` — 原子任务清单
- `context.md` — 上下文与设计取舍（有取舍时）
- `verification.md` — 验证记录（RED→GREEN→REFACTOR 执行时填）

## 全局约定

见根目录 `CLAUDE.md`（项目宪法）、`../domain.md`（领域术语）、`../constraints.md`（约束清单）。
