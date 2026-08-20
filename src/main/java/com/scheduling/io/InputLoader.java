package com.scheduling.io;

import com.scheduling.domain.Employee;
import com.scheduling.domain.LaborRules;
import com.scheduling.domain.Leave;
import com.scheduling.domain.Shift;
import com.scheduling.domain.TrafficEntry;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * 输入数据门面：组合五个解析器，从单个目录加载全部输入。
 *
 * <p>任一文件缺失或格式错误都会抛出 {@link InputException}（fail-fast），
 * 绝不静默吞掉错误。</p>
 */
public class InputLoader {

    private final EmployeeParser employeeParser = new EmployeeParser();
    private final LeaveParser leaveParser = new LeaveParser();
    private final ShiftParser shiftParser = new ShiftParser();
    private final TrafficParser trafficParser = new TrafficParser();
    private final LaborRulesParser laborRulesParser = new LaborRulesParser();

    public InputData load(Path dir) {
        if (dir == null || !Files.isDirectory(dir)) {
            throw new InputException("输入目录不存在或不是目录: " + dir);
        }
        List<Employee> employees = parse(dir.resolve("employees.json"), employeeParser::parse);
        List<Leave> leaves = parse(dir.resolve("leaves.json"), leaveParser::parse);
        List<Shift> shifts = parse(dir.resolve("shifts.json"), shiftParser::parse);
        List<TrafficEntry> traffic = parse(dir.resolve("traffic.csv"), trafficParser::parse);
        LaborRules laborRules = parse(dir.resolve("labor_rules.md"), laborRulesParser::parse);
        return new InputData(employees, leaves, shifts, traffic, laborRules);
    }

    private <T> T parse(Path file, CheckedParser<T> parser) {
        try {
            return parser.parse(file);
        } catch (Exception e) {
            throw new InputException("无法解析输入文件: " + file, e);
        }
    }

    @FunctionalInterface
    private interface CheckedParser<T> {
        T parse(Path file) throws Exception;
    }
}
