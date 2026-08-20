# 排班求解引擎选用 Timefold Solver（社区版）

在 Java + Spring Boot 栈上实现排班核心，选用 **Timefold Solver 社区版**作为求解引擎，而非 OR-Tools CP-SAT、Choco 或自研启发式。Timefold 是已停止维护的 OptaPlanner 的官方继任者（2023 年 fork），JVM 原生、有 Spring Boot 集成与员工排班 quickstart，硬/软约束通过 ConstraintStreams 打分天然映射 PRD 的"硬约束 + 软偏好"。可解释打分改由自写校验器实现（PRD 本就要求），从而规避 Timefold 2.0 把解释性 API 移入付费版的限制。

## Considered Options

- **OR-Tools CP-SAT**：可给出可证最优/最小违规，但 Java 绑定体验不如 Python，且偏离 Spring 生态惯例。
- **Choco**：纯 Java CP，生态弱、上手慢。
- **自研贪心/启发式**：可解释性最好但最优性无保证，更适合作为多策略对比的 baseline。

## Consequences

- 排班质量无最优性保证（元启发式），但对此规模通常足够。
- 依赖自写校验器产出"可解释打分 / 最小违规"报告。
