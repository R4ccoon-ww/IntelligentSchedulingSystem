package com.scheduling.demand;

import com.scheduling.domain.TrafficEntry;

import java.time.LocalDate;
import java.util.List;

/**
 * 客流预测：对未来某日期某时间桶，取过去 4 个同星期几日期同一时间桶的平均客流。
 */
public class TrafficForecaster {

    /** 参考窗口大小（周数）。 */
    private static final int WEEKS = 4;

    /**
     * 预测 {@code date} 当天 {@code bucket} 时间桶的客流。
     *
     * @return 过去 4 个同星期几日期同一 bucket 计数的平均值；缺失的参考日期按 0 计。
     */
    public double forecast(List<TrafficEntry> traffic, LocalDate date, String bucket) {
        long sum = 0;
        for (int weeksAgo = 1; weeksAgo <= WEEKS; weeksAgo++) {
            LocalDate reference = date.minusDays(weeksAgo * 7L);
            sum += countFor(traffic, reference, bucket);
        }
        return sum / (double) WEEKS;
    }

    private int countFor(List<TrafficEntry> traffic, LocalDate date, String bucket) {
        for (TrafficEntry entry : traffic) {
            if (entry.date().equals(date) && entry.timeBucket().equals(bucket)) {
                return entry.count();
            }
        }
        return 0;
    }
}
