# scheduler：需求与验收标准（EARS）

用 Timefold 求解：为每个 ShiftSlot 指派员工，硬约束必须满足，软约束尽量满足；不可满足时给最小违规方案。

## 需求

- **REQ-1** When 求解启动，the system shall 为每个 ShiftSlot 指派一个 Employee，或标记为未指派（人手不足时）。
- **REQ-2** The system shall 满足硬约束 H1–H5（人数、技能、不重叠、请假、劳动规则）。
- **REQ-3** The system shall 在硬约束满足前提下尽量满足软约束 S1–S3（偏好班次类型、偏好休息日、公平/均衡）。
- **REQ-4** When 不可满足（人手/技能不足、请假集中），the system shall 按 **H3 > H4 > H2 > H1 > H5** 的优先级给出最小违规方案。
- **REQ-5** The system shall 产出排班结果与硬/软总得分（详细逐约束分解由 validator spec 独立产出）。

## 验收标准

- AC-1 可行场景下硬分 = 0（所有硬约束满足）。
- AC-2 技能不符、请假、时间重叠的指派不会出现在结果中。
- AC-3 软约束在硬分=0 的前提下尽量优化（软分越高越好）。
- AC-4 不可满足场景按优先级最小违规（如宁缺 H1 人数，不破 H3 不重叠）。
- AC-5 同输入同配置多次求解结果一致（固定随机种子）。

## 约束定义（见 ../constraints.md）

硬 H1–H5，软 S1–S3，硬约束违规优先级 H3 > H4 > H2 > H1 > H5。
