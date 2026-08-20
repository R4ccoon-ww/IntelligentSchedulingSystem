# validator：需求与验收标准（EARS）

独立校验器：重新校验排班结果，产出 `violations.txt` 与打分分解。**绝不复用求解器代码**，作为独立裁判。

## 需求

- **REQ-1** The system shall 独立重新校验排班结果的所有硬约束 H1–H5（人数、技能、不重叠、请假、劳动规则）。
- **REQ-2** The system shall 统计软约束 S1–S3（偏好班次类型、偏好休息日、公平/均衡）的满足情况。
- **REQ-3** The system shall 产出 `violations.txt`，列出所有违规明细。
- **REQ-4** The system shall 产出打分分解（硬分、软分、逐约束命中/违规）。
- **REQ-5** The validator shall 不引用求解器或约束流代码（独立实现）。

## 验收标准

- AC-1 对已知违规的排班结果，校验器能准确报告对应违规（约束 ID + 位置 + 原因）。
- AC-2 对合法排班结果，报告 0 条硬违规。
- AC-3 `violations.txt` 每条含：约束 ID、严重级别、涉及的槽位/员工、原因。
- AC-4 打分分解与 `../constraints.md` 定义一致。
- AC-5 校验器代码与 `com.scheduling.solver` 包零依赖。
