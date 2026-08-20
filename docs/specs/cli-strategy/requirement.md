# cli-strategy：需求与验收标准（EARS）

CLI 编排完整流水线，提供贪心 baseline 与多策略对比，产出结果与分析，保证可复现。

## 需求

- **REQ-1** When 程序启动，the system shall 编排完整流水线：加载 → 需求预测 → 求解 → 校验 → 输出。
- **REQ-2** The system shall 输出 `schedule.json`（扁平槽位指派列表）。
- **REQ-3** The system shall 输出 `violations.txt`（由 validator 产出）。
- **REQ-4** The system shall 提供贪心 baseline 策略。
- **REQ-5** The system shall 对比各策略（满足率、硬/软分、耗时）。
- **REQ-6** The system shall 保证可复现（固定 seed + 输出排序稳定）。
- **REQ-7** The system shall 产出结果分析（可满足率、违规情况、优化建议）。

## 验收标准

- AC-1 运行后当前目录产出 `schedule.json` 与 `violations.txt`。
- AC-2 `schedule.json` 结构符合设计（见 design）。
- AC-3 贪心 baseline 可运行并产出结果。
- AC-4 多策略对比报告含满足率、硬/软分、耗时。
- AC-5 同输入同配置两次运行，`schedule.json` 完全一致。

## schedule.json 结构（决策 11）

```json
{
  "weekStart": "2026-08-24",
  "assignments": [
    { "date": "2026-08-24", "shiftId": "morning", "shiftName": "早班",
      "start": "08:00", "end": "16:00", "skill": "收银",
      "employeeId": "E001", "employeeName": "张三" }
  ]
}
```

- 一个槽位一条；未填槽位不进 schedule.json，写入 violations.txt。
- 跨午夜班次的 `date` 记开始日。
