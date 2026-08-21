# 文档导航

智能排班系统（命令行）的项目文档入口。按"我想知道什么"查下表。

## 我要知道…

| 我想知道 | 看这里 |
|----------|--------|
| 领域术语、实体定义（员工/班次/槽位/请假/技能/客流…） | [`domain.md`](./domain.md) |
| 约束有哪些、硬/软分类、权重、最小违规优先级 | [`constraints.md`](./constraints.md) |
| 模块分层、核心数据流、依赖关系 | [`architecture.md`](./architecture.md) |
| 为什么选 Java + Spring Boot / Timefold | [`adr/0001-timefold-solver.md`](./adr/0001-timefold-solver.md)、[`adr/0002-java-spring-boot.md`](./adr/0002-java-spring-boot.md) |
| 某个功能的需求 / 设计 / 实施计划 / 验证记录 | [`specs/README.md`](./specs/README.md) → 对应 spec |
| 怎么跑起来、环境、常用命令 | [`development.md`](./development.md) |
| 命令行参数、输入/输出文件格式、退出码 | [`api.md`](./api.md) |
| 测试怎么组织、怎么跑、覆盖率目标 | [`testing.md`](./testing.md) |
| 遇到报错 / 行为异常怎么排查 | [`troubleshooting.md`](./troubleshooting.md) |

## 快速入口

- 项目宪法（AI 协作规则）：根目录 [`CLAUDE.md`](../CLAUDE.md)
- 题目原文：根目录 [`智能排班系统-prd.txt`](../智能排班系统-prd.txt)

## 目录总览

```
docs/
├── README.md            # 本文件（导航）
├── domain.md            # 领域术语表
├── constraints.md       # 约束清单与优先级
├── architecture.md      # 系统架构
├── development.md       # 开发指南
├── api.md               # API/文件契约
├── testing.md           # 测试策略
├── troubleshooting.md   # 常见问题
├── adr/                 # 架构决策记录
└── specs/               # 功能规格（5 个 spec）
```
