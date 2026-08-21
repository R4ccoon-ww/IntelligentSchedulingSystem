# MR 说明：智能排班系统完整实现

## 概述

从零实现命令行智能排班系统：读 5 个输入文件 → 客流预测 → 排班求解 → 独立校验 → 输出 `schedule.json` + `violations.txt`。技术栈 **Java 21 + Spring Boot 3.4.3 + Timefold Solver 1.32.0**。

**规模**：56 提交、143 追踪文件、128 测试（0 失败）、行覆盖率 97.3%、约 2300 行主代码。已合并至 `main`。

## 改了什么

### 代码（`src/main/java/com/scheduling/`）

| 模块 | 行数 | 职责 |
|------|------|------|
| `domain` | 207 | 领域实体（Employee/Shift/ShiftSlot/Leave/TrafficEntry/LaborRules） |
| `io` | 388 | 5 个输入文件解析 + `InputLoader` 门面（fail-fast） |
| `demand` | 232 | 客流预测 → 班次人数 → 生成 `ShiftSlot` |
| `solver` | 403 | Timefold 求解：12 条约束（H1–H5 + S1–S3）+ `SchedulerService` |
| `validator` | 609 | 独立校验器 + 打分分解（与 `solver` 零依赖） |
| `cli` | 564 | 编排 + 贪心 baseline + 多策略对比 + 结果分析 |
| `config` | 20 | 共享约束权重常量 |

### 文档

`CLAUDE.md`（项目宪法）、`docs/` 下：领域术语表、约束清单、2 条 ADR、架构/开发/API/测试/排障/质量门禁、5 个 spec（各 requirement/design/plan/tasks/context/verification 六件套）。

## 为什么这么改

- **项目要求**：硬约束（人数/技能/请假/劳动规则）+ 软约束（偏好）+ 可解释打分 + 多策略对比 + 最小违规方案 + 可复现。
- **技术栈**（ADR 0002）：Java + Spring Boot——团队技术栈惯性；CLI 用 Spring Boot 属刻意选择。
- **求解引擎**（ADR 0001）：Timefold 社区版——OptaPlanner 的官方继任者，Spring Boot 集成 + 员工排班 quickstart；可解释打分改由自写校验器实现（规避 2.0 付费解释 API）。
- **一岗一槽**：`ShiftSlot` 为原子指派单位，班次需 N 人则拆 N 槽。
- **校验器独立于求解器**（项目宪法）：保证"约束校验正确性"可信，避免自证。

## 设计取舍

- **加权硬分（近似优先级）** vs `HardMediumSoftScore`：5 层硬约束用权重 10 倍分离（H3=100000 > H4=10000 > H2=1000 > H1=100 > H5=10），本规模足够，非严格字典序。
- **over-constrained（nullable 变量 + 未指派惩罚）**：人手不足时允许留空，按权重做最小违规。
- **`@PlanningId` 代理 id**：同班次同技能 N 个槽位无自然唯一键，需代理 id 才能正确去重。
- **跨午夜夜班"次日尾段"近似**：只取开始日桶客流（待真实数据校准）。
- **贪心 baseline 复用 validator checker**：委托独立校验器的 checker 判定硬约束，消除规则漂移。
- **终止条件 `unimprovedStepCount` 而非 `bestScoreFeasible`**：后者停在首个硬可行解、不优化软分。

## 怎么验证

```bash
./mvnw clean verify                          # 全量回归：128 测试 + 覆盖率门禁（jacoco:check）
./mvnw test jacoco:report                    # 行覆盖率 97.3%（核心三模块 ~99%）
./mvnw spring-boot:run -Dspring-boot.run.arguments="--input src/test/resources --output target/smoke --week-start 2026-08-24 --strategy timefold"
```

- **128 测试**覆盖：解析边界（跨午夜/跨天请假）、预测/换算/拆分、12 条约束（`ConstraintVerifier` 逐条）、校验器逐约束、贪心硬约束、CLI 参数解析、可复现（两次运行 `schedule.json` 逐字节一致）。
- **求解器 ↔ 校验器一致性**：冒烟硬分 −3830（求解器）== 3830（校验器），两份独立实现结果逐位一致。
- **端到端冒烟**：真实产出 `schedule.json`（11 指派）+ `violations.txt`（41 违规）。
- **质量门禁**：`docs/quality-gates.md` 定义了测试/覆盖率/复杂度/SonarQube/延迟 P95/P99 的及格线；测试、覆盖率（`jacoco:check` 已硬执行）、可复现、一致性四道已通过，SonarQube 与延迟待工具接入。

## 风险 / 未完成

- **待真实数据校准**：输入 schema、跨午夜尾段、capacity=20、劳动规则默认值均为假设（附件 `考题-智能排班系统/` 尚未提供）。
- **backlog**：`%f` 未用 `Locale.ROOT`、`--capacity` 异常类型不一致。
- **门禁未强制**：SonarQube（需服务端）、延迟 P95/P99（需基准脚本）已定义未接入。
- **已知 Minor**：S2/S3 不计零班员工、H5 rest-between 按员工布尔粒度、Late Acceptance 严格最优点空转（仅测试时长）。
