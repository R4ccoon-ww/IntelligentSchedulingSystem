package com.scheduling.cli;

import com.scheduling.demand.DemandService;
import com.scheduling.domain.ShiftSlot;
import com.scheduling.io.InputData;
import com.scheduling.io.InputLoader;
import com.scheduling.validator.ValidationReport;
import com.scheduling.validator.ValidatorService;
import com.scheduling.validator.ViolationWriter;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

/**
 * CLI 编排入口（Spring {@link CommandLineRunner}）。
 *
 * <p>流水线：加载输入 → 需求预测 → 策略求解 → 写出 {@code schedule.json} →
 * 校验 → 写出 {@code violations.txt}。核心逻辑放在 {@link #runScheduling}，
 * 供单元测试在无 Spring 上下文下直接调用。</p>
 */
@Component
public class SchedulingCli implements CommandLineRunner {

    private static final int DEFAULT_CAPACITY = 20;

    private final InputLoader inputLoader = new InputLoader();
    private final DemandService demandService = new DemandService();
    private final ValidatorService validatorService = new ValidatorService();
    private final ScheduleWriter scheduleWriter = new ScheduleWriter();
    private final ViolationWriter violationWriter = new ViolationWriter();

    @Override
    public void run(String... args) throws Exception {
        CliOptions options = CliOptions.parse(args);
        runScheduling(options.inputDir(), options.outputDir(), options.weekStart(),
                options.capacity(), options.strategy());
    }

    /**
     * 可测试的核心流水线：读输入、预测、求解、写出 schedule.json 与 violations.txt。
     */
    public void runScheduling(Path inputDir, Path outputDir, LocalDate weekStart,
                              int capacity, Strategy strategy) throws IOException {
        InputData data = inputLoader.load(inputDir);
        List<ShiftSlot> slots = demandService.plan(data.traffic(), data.shifts(), weekStart, capacity);
        List<ShiftSlot> solved = strategy.solve(slots, data.employees(), data.leaves(), data.laborRules());

        scheduleWriter.write(outputDir.resolve("schedule.json"), weekStart, solved);

        ValidationReport report = validatorService.validate(
                solved, data.employees(), data.leaves(), data.laborRules());
        violationWriter.write(report, outputDir.resolve("violations.txt"));
    }

    private record CliOptions(Path inputDir, Path outputDir, LocalDate weekStart,
                              int capacity, Strategy strategy) {

        private static CliOptions parse(String[] args) {
            Path inputDir = null;
            Path outputDir = null;
            LocalDate weekStart = nextMonday();
            int capacity = DEFAULT_CAPACITY;
            String strategyName = "greedy";

            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--input" -> inputDir = Path.of(requireValue(args, ++i, "--input"));
                    case "--output" -> outputDir = Path.of(requireValue(args, ++i, "--output"));
                    case "--week-start" -> weekStart = LocalDate.parse(requireValue(args, ++i, "--week-start"));
                    case "--capacity" -> capacity = Integer.parseInt(requireValue(args, ++i, "--capacity"));
                    case "--strategy" -> strategyName = requireValue(args, ++i, "--strategy");
                    default -> throw new IllegalArgumentException("未知参数: " + args[i]);
                }
            }

            if (inputDir == null) {
                throw new IllegalArgumentException("缺少 --input <输入目录> 参数");
            }
            if (outputDir == null) {
                outputDir = inputDir;
            }
            Strategy strategy = switch (strategyName) {
                case "greedy" -> new GreedyStrategy();
                case "timefold" -> new TimefoldStrategy();
                default -> throw new IllegalArgumentException("未知策略: " + strategyName + "（可选 greedy / timefold）");
            };
            return new CliOptions(inputDir, outputDir, weekStart, capacity, strategy);
        }

        private static String requireValue(String[] args, int index, String option) {
            if (index >= args.length) {
                throw new IllegalArgumentException(option + " 缺少取值");
            }
            return args[index];
        }

        private static LocalDate nextMonday() {
            return LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        }
    }
}
