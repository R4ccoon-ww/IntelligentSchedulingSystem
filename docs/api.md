# API 规范

本程序是命令行工具，无 HTTP 接口。"API"指：命令行参数、输入/输出文件契约、退出码与错误。

## 1. 命令行接口

见 `development.md` 的参数表。摘要：

```
--input <dir>  --output <dir>  --week-start <YYYY-MM-DD>  --capacity <int>  --strategy greedy|timefold
```

## 2. 输入文件契约（假设 schema，待真实数据校准）

目录 `考题-智能排班系统/`（示例见 `src/test/resources`）：

| 文件 | 格式 | 说明 |
|------|------|------|
| `employees.json` | JSON 数组 | `{id, name, skills[], preferredShiftTypes[], preferredRestDays[], notes}` |
| `leaves.json` | JSON 数组 | `{employeeId, startDate, endDate}`（可跨天） |
| `shifts.json` | JSON 数组 | `{id, name, start "HH:mm", end "HH:mm", requiredBySkill{技能:人数}}` |
| `traffic.csv` | CSV | 表头 `date,timeBucket,count`；`timeBucket` 如 `"08:00-09:00"` |
| `labor_rules.md` | `key=value` 行 | `max_daily_hours`、`max_weekly_hours`、`max_consecutive_days`、`min_rest_hours`、`min_rest_days_per_week`（缺省回退默认） |

## 3. 输出文件契约

### `schedule.json`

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

- 仅含已指派槽位；`assignments` 按 `(date, shiftId, skill, employeeId)` 排序。
- 跨午夜班次 `date` 记开始日。

### `violations.txt`

每行一条硬约束违规，随后附打分分解：

```
[硬] H1 人数 | 2026-08-24 早班 主管 → (未指派)
硬分 = H1×100 + H2×1000 + H3×100000 + H4×10000 + H5×10 = 3830
软分 = S1 + S2 - S3 = -12
```

## 4. 退出码与错误

| 场景 | 表现 |
|------|------|
| 成功 | 退出码 0，产出 `schedule.json` + `violations.txt` |
| 输入文件缺失 / 格式非法 | 抛 `com.scheduling.io.InputException`（带 cause），退出码非 0 |
| CLI 参数错误（缺 `--input`、未知参数、非法 `--capacity` 等） | 抛 `IllegalArgumentException`，退出码非 0 |
| 求解器内部失败 | 异常向上抛出，退出码非 0 |

## 5. 核心 Java 接口（供扩展策略/报告）

```java
// com.scheduling.cli.Strategy
List<ShiftSlot> solve(List<ShiftSlot> slots, List<Employee> employees,
                      List<Leave> leaves, LaborRules rules);
```

- `GreedyStrategy`、`TimefoldStrategy` 实现该接口。
- 校验入口：`ValidatorService.validate(slots, employees, leaves, rules)` → `ValidationReport`。
