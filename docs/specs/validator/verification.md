# validator 验证记录（RED→GREEN→REFACTOR）

> 对应 `plan.md` 的 7 个 TDD 切片 + 1 轮审查重构。独立校验器，与 `com.scheduling.solver` 零依赖。本 spec 完成后全量 **110 测试通过**。

## Slice 1：H1 人数检查

- **RED 失败原因**：编译失败（`HeadcountChecker`/`Violation` 不存在）。
- **最小 GREEN 改动**：`Violation`（record）+ `HeadcountChecker.check`（`employee==null` → 违规）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=HeadcountCheckerTest test`
- **剩余风险**：无。

## Slice 2：H2 技能检查

- **RED 失败原因**：编译失败。
- **最小 GREEN 改动**：`SkillChecker`（员工缺槽位技能 → 违规，weight 1000）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=SkillCheckerTest test`
- **剩余风险**：无。

## Slice 3：H3 不重叠检查

- **RED 失败原因**：编译失败。
- **最小 GREEN 改动**：`OverlapChecker`（同员工半开区间重叠，含相同时间、跨午夜绝对时间，weight 100000）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=OverlapCheckerTest test`
- **剩余风险**：无。

## Slice 4：H4 请假检查

- **RED 失败原因**：编译失败。
- **最小 GREEN 改动**：`LeaveChecker`（`startDate<=date<=endDate` 含跨天，weight 10000）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=LeaveCheckerTest test`
- **剩余风险**：无。

## Slice 5：H5 劳动规则检查

- **RED 失败原因**：编译失败。
- **最小 GREEN 改动**：`LaborRuleChecker`（每日/每周/连续/班间休息/周休 5 子规则，weight 10）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=LaborRuleCheckerTest test`
- **剩余风险**：每日聚合用 `HashMap`（`LocalDate` 键迭代顺序实际确定但非契约保证）。

## Slice 6：软约束统计 + 打分分解

- **RED 失败原因**：编译失败（scorer/`ScoreBreakdown` 不存在）。
- **最小 GREEN 改动**：`PreferenceScorer`（S1/S2）、`FairnessScorer`（S3）、`ScoreBreakdown`（硬分/软分 + 逐约束 map）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=ScoreBreakdownTest,FairnessScorerTest,PreferenceScorerTest test`
- **剩余风险**：S2/S3 与 solver 一致地不计零班员工。

## Slice 7：ValidatorService + ViolationWriter

- **RED 失败原因**：编译失败。
- **最小 GREEN 改动**：`ValidatorService.validate`（组合 5 checker + 2 scorer）→ `ValidationReport`；`ViolationWriter`（`violations.txt` 每行一条违规 + 打分文本）。
- **Refactor**：无。
- **验证命令**：`./mvnw -Dtest=ValidatorServiceTest test`
- **剩余风险**：无。

## 审查重构（`refactor(validator): extract shared constraint weights`）

- **动机**：硬约束权重在 solver 与 validator **两处重复**，一旦改动会静默漂移。
- **改动**：抽 `com.scheduling.config.ConstraintWeights`（H1–H5 常量），solver 与 validator 同引用；validator 内抽 `DurationUtil` 去重 `durationOf`。
- **Refactor**：是（常量抽取 + 去重）。
- **验证命令**：`./mvnw test`
- **剩余风险**：无（独立性与一致性均已核对）。

## 汇总

- 全量测试：`./mvnw test` → 110 通过、0 失败。
- 独立性与一致性：审查确认 `grep "import com.scheduling.solver"` 零匹配；逐约束与 `SchedulingConstraintProvider` 语义一致。

## 最终验证小结

- **命令与结果**：`./mvnw -Dtest=<Checker|Scorer>Test test` 全绿；全量 128 通过、0 失败。
- **失败后的修复与复跑**：审查重构一轮（`60823f3`）——权重常量抽取到 `ConstraintWeights`（非测试失败，防漂移维护性重构）。
- **必要的人工验证记录**：独立性人工核对——`grep "import com.scheduling.solver"` 零匹配；逐约束与 `SchedulingConstraintProvider` 语义对照一致。
- **未执行项与剩余风险**：无。
