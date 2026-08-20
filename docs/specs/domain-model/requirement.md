# domain-model：需求与验收标准（EARS）

解析 5 个输入文件，构建领域模型（术语见 `../domain.md`）。本 spec 不做任何排班/求解。

## 输入解析

- **REQ-1** When 程序启动，the system shall 从 `考题-智能排班系统/` 读取 `employees.json`、`leaves.json`、`shifts.json`、`traffic.csv`、`labor_rules.md`。
- **REQ-2** When 解析 `employees.json`，the system shall 产出 Employee（id、姓名、技能集合、偏好班次类型、偏好休息日、备注）。
- **REQ-3** When 解析 `leaves.json`，the system shall 产出 Leave（员工、起始日、结束日），支持跨天。
- **REQ-4** When 解析 `shifts.json`，the system shall 产出 Shift（id、名称、时间窗、按技能的所需人数）。
- **REQ-5** When 解析 `traffic.csv`，the system shall 产出按时间桶的过去 4 周客流。
- **REQ-6** When 解析 `labor_rules.md`，the system shall 产出可配置的劳动规则阈值。
- **REQ-7** When 输入文件缺失或格式非法，the system shall 报错并退出，错误信息指明文件与原因。

## 验收标准

- AC-1 给定合法样例文件，加载产出完整领域对象，字段与文件一致。
- AC-2 跨天请假（如 start=周一、end=周三）被正确表示，不丢天数。
- AC-3 跨午夜班次被识别（`end <= start` 时 `crossesMidnight=true`）。
- AC-4 技能按二元标签处理（无等级）。
- AC-5 "备注"字段原样保留，不参与任何约束逻辑。
- AC-6 缺失文件 / 坏 JSON / 坏 CSV 时，程序以非零码退出并给出明确错误。
