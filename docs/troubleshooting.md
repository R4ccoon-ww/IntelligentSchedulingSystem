# 常见问题排查

## 运行期

### 硬分非 0（`violations.txt` 里有一堆 H1/H5 违规）

**不是 bug**。说明问题过约束（人手或技能不足），程序按"最小违规方案"处理：优先牺牲低优先级 H1（未指派）/H5（劳动规则），绝不破 H3/H4/H2。样例数据就是这样（49 槽位 vs 2 名可用技能员工）。见 `constraints.md` 的优先级。

### 夜班（跨午夜）需求似乎偏低

跨午夜班次的"次日尾段"客流按**开始日桶近似**（见 `specs/demand-forecast/context.md`）。待真实 `traffic.csv`/`shifts.json` 到位后校准。

### `schedule.json` 的 `assignments` 为空

可能是 `traffic.csv` 的日期与 `--week-start` 不匹配（预测用同星期几的前 4 周数据，匹配不到则客流为 0 → 零槽位）。核对 `traffic.csv` 是否覆盖 `week-start` 往前 4 个同星期几。

### 求解偶尔很慢（数秒到 ~30s）

Timefold 局部搜索在**严格最优点**（无可改进移动）可能空转到 30s 兜底终止（`SchedulerService` 的 fallback）。结果仍确定（固定 seed），只是耗时。大规模数据可调 `withUnimprovedStepCountLimit` / 兜底时间。

## 构建期

### 首次 `./mvnw` 很慢

首次会下载 Maven 3.9.6 + 全部依赖（Spring Boot、Timefold 等），属正常；之后走本地缓存。

### `Tests run` 报 cwd 相关失败

多个测试用 `Path.of("src/test/resources")` 读样例，**依赖工作目录在项目根**。用 `mvn test` 运行即正常；若在别的目录跑 IDE 测试可能失败，可改为 classpath 加载。

## 参数/错误

### `--capacity` 传非数字抛 `NumberFormatException`

已知不一致：`--capacity` 用 `Integer.parseInt`，而其它参数错误抛 `IllegalArgumentException`。属 Minor backlog。

### 输入文件缺失/格式非法

统一抛 `com.scheduling.io.InputException`（带 cause），退出码非 0，错误信息指明文件与原因。

## 一致性核对

### 校验器打分与求解器打分不一致

说明约束权重/语义漂移了。两者各自实现同一套约束，权重统一在 `com.scheduling.config.ConstraintWeights`；先核对那里与 `SchedulingConstraintProvider`/validator 的 checker。
