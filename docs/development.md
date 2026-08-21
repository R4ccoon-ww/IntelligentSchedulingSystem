# 开发指南

## 环境准备

- **JDK 21**：本项目使用 Java 21（如 Liberica JDK 21，`JAVA_HOME` 已指向即可）。
- **Maven**：无需全局安装，使用项目内的 Maven Wrapper（`mvnw` / `mvnw.cmd`，会自动下载 Maven 3.9.6）。
- **网络**：首次构建需访问 Maven Central 下载依赖（Spring Boot、Timefold、Jackson、commons-csv）。
- **Git**：仓库已初始化，开发分支为 `feature/scheduler`。

## 启动方式

命令行运行（读输入 → 预测 → 求解 → 输出）：

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--input <输入目录> --output <输出目录> --week-start 2026-08-24 --strategy timefold"
```

参数（`SchedulingCli` 解析）：

| 参数 | 必填 | 默认 | 说明 |
|------|------|------|------|
| `--input <dir>` | 是 | — | 含 5 个输入文件的目录 |
| `--output <dir>` | 否 | 同 `--input` | 输出目录（需已存在） |
| `--week-start <YYYY-MM-DD>` | 否 | 下周一 | 排班周起始日 |
| `--capacity <int>` | 否 | 20 | 每人每小时服务客流 |
| `--strategy <name>` | 否 | `greedy` | `greedy` 或 `timefold` |

示例：用样例数据跑 `timefold` 策略，输出到 `target/smoke`：

```bash
mkdir -p target/smoke
./mvnw spring-boot:run -Dspring-boot.run.arguments="--input src/test/resources --output target/smoke --week-start 2026-08-24 --strategy timefold"
```

## 常用命令

```bash
# 跑全量测试
./mvnw test

# 跑单个测试类
./mvnw -Dtest=GreedyStrategyTest test

# 只编译（跳过测试）
./mvnw -q -DskipTests compile

# 打包可执行 jar
./mvnw package
java -jar target/scheduling-system-0.0.1-SNAPSHOT.jar --input src/test/resources --strategy timefold
```

## 项目约定

- 领域术语见 `docs/domain.md`；约束与打分见 `docs/constraints.md`；决策见 `docs/adr/`。
- 每个 spec 的实现步骤见 `docs/specs/<spec>/plan.md`（TDD 切片），验证记录见其 `verification.md`。
- **校验器不得 import `com.scheduling.solver`**（项目宪法）。
