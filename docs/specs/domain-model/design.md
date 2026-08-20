# domain-model：技术设计

## 包结构

- `com.scheduling.domain` — 领域实体（不可变 Java record）
- `com.scheduling.io` — 解析器（JSON/CSV/Markdown → 领域对象）

## 实体（除 ShiftSlot 外为 record）

- `Employee(String id, String name, Set<String> skills, Set<String> preferredShiftTypes, Set<DayOfWeek> preferredRestDays, String notes)`
- `Shift(String id, String name, LocalTime start, LocalTime end, boolean crossesMidnight, Map<String,Integer> requiredBySkill)`
- `ShiftSlot`（可变类）：`LocalDate date, Shift shift, String skill, LocalDateTime startAt, LocalDateTime endAt`，另持有可变的 `Employee employee`（求解器赋值，见 scheduler spec）——排班原子单位（生成见 demand-forecast spec）
- `Leave(String employeeId, LocalDate startDate, LocalDate endDate)`
- `TrafficEntry(LocalDate date, String timeBucket, int count)`
- `LaborRules(int maxDailyHours, int maxWeeklyHours, int maxConsecutiveDays, int minRestHours, int minRestDaysPerWeek)`

## 时间表示

- 日期用 `LocalDate`，时刻用 `LocalTime`。
- 班次时间窗用 `(start, end, crossesMidnight)`；`crossesMidnight = end <= start`。
- `ShiftSlot.startAt/endAt` 用绝对 `LocalDateTime`，跨午夜班次归属开始日。

## 解析

- JSON（employees/leaves/shifts）：Jackson `ObjectMapper`，解析到 DTO 再映射为领域 record。
- CSV（traffic）：`CSVReader`（commons-csv），首行表头。
- Markdown（labor_rules）：按 `键=值` 阈值解析为 `LaborRules`，未提供的键用默认值（每日≤8h、每周≤40h、连续≤6 天、班间休息≥11h、周休≥1 天）。

## 关键决策

- 技能用 `String`（数据驱动），不做 enum——技能集未知。
- 解析失败 fail-fast：抛异常 → 上层捕获 → 非零退出，绝不静默吞错。
- 实体除 `ShiftSlot` 外用 record 保证不可变；`ShiftSlot` 为可变类（持有待求解器赋值的 `employee`）。

## 假设输入格式（数据未提供，待校准）

字段名与结构为**假设**，真实数据到手后需重读校准。

### employees.json（JSON 数组）

```json
[ { "id": "E001", "name": "张三", "skills": ["收银", "主管"],
    "preferredShiftTypes": ["早班"], "preferredRestDays": ["MONDAY"], "notes": "" } ]
```

### leaves.json（JSON 数组）

```json
[ { "employeeId": "E001", "startDate": "2026-08-24", "endDate": "2026-08-26" } ]
```

### shifts.json（JSON 数组）

```json
[ { "id": "morning", "name": "早班", "start": "08:00", "end": "16:00",
    "requiredBySkill": { "收银": 2, "主管": 1 } } ]
```

### traffic.csv

表头 `date,timeBucket,count`，示例行 `2026-07-27,08:00-09:00,120`。

### labor_rules.md

`键=值` 行，如 `max_daily_hours=8`；缺省用默认值（每日≤8h、每周≤40h、连续≤6 天、班间休息≥11h、周休≥1 天）。
