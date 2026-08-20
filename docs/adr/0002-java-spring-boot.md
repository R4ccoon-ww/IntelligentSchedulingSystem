# 采用 Java + Spring Boot 作为实现栈

用 **Java + Spring Boot** 实现命令行排班程序，而非 Python（脚本更快但偏离用户技术栈）或纯 Java（无框架、更轻量）。选择依据是用户的技术栈惯性及项目结构模板暗示的 Spring Boot 方向。注意：对"纯 CLI 程序"而言 Spring Boot 偏重，此处属于刻意选择，后续读者不要把它"优化"回轻量方案。

## Considered Options

- **Python 3**：CLI 处理 JSON/CSV/MD 最省事、OR-Tools 的 Python 绑定最成熟，但不符合用户技术栈。
- **纯 Java（无框架）**：更轻量，但失去 Spring Boot 的依赖注入/配置/打包便利。
