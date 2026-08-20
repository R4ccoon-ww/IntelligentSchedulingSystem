package com.scheduling.demand;

import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;
import com.scheduling.domain.TrafficEntry;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * 需求预测门面：组合预测 → 人数换算 → 技能拆分 → 槽位生成，产出下周全部 {@link ShiftSlot}。
 */
public class DemandService {

    private static final int WEEK_DAYS = 7;
    private static final int MINUTES_PER_DAY = 1440;

    private final TrafficForecaster forecaster = new TrafficForecaster();
    private final StaffingCalculator staffing = new StaffingCalculator();
    private final SkillAllocator allocator = new SkillAllocator();
    private final SlotGenerator generator = new SlotGenerator();

    /**
     * 为 {@code weekStart} 起 7 天、每个班次实例，按覆盖时间桶的预测客流生成槽位。
     *
     * @param traffic             过去 4 周客流
     * @param shifts              班次定义
     * @param weekStart           下周起始日（周一）
     * @param capacityPerEmployee 每人服务容量
     * @return 全部槽位（未指派员工）；同输入同配置结果稳定、无随机。
     */
    public List<ShiftSlot> plan(List<TrafficEntry> traffic, List<Shift> shifts,
                                LocalDate weekStart, int capacityPerEmployee) {
        List<String> buckets = distinctBuckets(traffic);
        List<ShiftSlot> slots = new ArrayList<>();

        for (int day = 0; day < WEEK_DAYS; day++) {
            LocalDate date = weekStart.plusDays(day);
            for (Shift shift : shifts) {
                double forecastSum = 0;
                for (String bucket : buckets) {
                    if (covers(shift, bucket)) {
                        forecastSum += forecaster.forecast(traffic, date, bucket);
                    }
                }
                int total = staffing.headcount(forecastSum, capacityPerEmployee);
                if (total == 0) {
                    continue;
                }
                Map<String, Integer> perSkill = allocator.allocate(total, shift.requiredBySkill());
                for (Map.Entry<String, Integer> entry : perSkill.entrySet()) {
                    if (entry.getValue() > 0) {
                        slots.addAll(generator.generate(date, shift, entry.getKey(), entry.getValue()));
                    }
                }
            }
        }
        return slots;
    }

    private List<String> distinctBuckets(List<TrafficEntry> traffic) {
        TreeSet<String> buckets = new TreeSet<>();
        for (TrafficEntry entry : traffic) {
            buckets.add(entry.timeBucket());
        }
        return new ArrayList<>(buckets);
    }

    private boolean covers(Shift shift, String bucket) {
        int[] range = parseBucket(bucket);
        int bucketStart = range[0];
        int bucketEnd = range[1];
        int shiftStart = toMinutes(shift.start());
        int shiftEnd = toMinutes(shift.end()) + (shift.crossesMidnight() ? MINUTES_PER_DAY : 0);
        return bucketStart < shiftEnd && bucketEnd > shiftStart;
    }

    private int[] parseBucket(String bucket) {
        String[] parts = bucket.split("-");
        int endMinutes = toMinutes(parts[1]);
        if (endMinutes == 0) {
            endMinutes = MINUTES_PER_DAY;
        }
        return new int[]{toMinutes(parts[0]), endMinutes};
    }

    private int toMinutes(LocalTime time) {
        return time.getHour() * 60 + time.getMinute();
    }

    private int toMinutes(String hhmm) {
        String[] parts = hhmm.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }
}
