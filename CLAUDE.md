# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

开工前先读 `智能排班系统-prd.txt`（题目）与本文件。

## 项目概述

命令行**智能排班系统**：基于员工信息、请假、班次需求、客流与劳动规则，自动生成下一周排班（输出 `schedule.json` + `violations.txt`）。

## 领域语言

以 `docs/domain.md` 为准（术语表，不含实现细节）。写作与命名使用其中的规范词，冲突时按 `_Avoid_` 取舍：

- 员工 Employee、班次 Shift、班次槽位 ShiftSlot、请假 Leave、技能 Skill、偏好 Preference、客流 Traffic、排班 Schedule、劳动规则 LaborRule。
- 排班的原子指派单位是 **ShiftSlot（一岗一槽）**：班次需 N 人则拆 N 个槽位，每槽恰好 1 人。

## 关键决策（详见 docs/adr/）

- 技术栈：**Java + Spring Boot**（`docs/adr/0002-java-spring-boot.md`）。CLI 程序却用 Spring Boot 是**刻意选择**，不要"优化"回轻量方案。
- 求解引擎：**Timefold Solver 社区版**（`docs/adr/0001-timefold-solver.md`）。OptaPlanner 已停维护，Timefold 是继任者；可解释打分靠自写校验器实现，不依赖其付费解释 API。

## 约束与打分（详见 docs/constraints.md）

- 硬约束 H1–H5：人数、技能、不重叠、请假、劳动规则（每日≤8h、每周≤40h、连续≤6 天、班间休息≥11h、周休≥1 天）。
- 软约束 S1–S3：偏好班次类型、偏好休息日、公平/均衡（等权）。
- 不可满足时按 **H3 > H4 > H2 > H1 > H5** 的优先级做最小违规。

## 项目宪法（不可违背）

1. **校验器独立于求解器**：`violations.txt` 与打分分解由独立校验脚本产出，**不得复用求解器代码**，否则"约束校验正确性"不可信。
2. **可复现**：固定随机种子、输出排序稳定；同输入同配置多次运行结果必须一致。
3. **客流驱动人数**：班次所需人数由 `traffic` 预测确定，而非 `shifts.json` 的固定值。

## 数据与假设（重要）

输入附件目录 `考题-智能排班系统/`（`employees.json`、`leaves.json`、`shifts.json`、`traffic.csv`、`labor_rules.md`）**尚未提供**，以下为**假设**，数据到位后必须重读校准：

- 劳动规则：上述 5 条默认值，做成可配置。
- 技能：二元标签（无等级）。
- 偏好：班次类型 + 休息日。
- "备注"字段：不透明自由文本，不参与约束/打分。
- "下周"：下周一 00:00 起 7 天。
- 班次时间窗可跨午夜，归属开始日。

## 构建 / 运行

代码尚未创建。实现后在此补充构建、测试、运行单测/单例的命令。
