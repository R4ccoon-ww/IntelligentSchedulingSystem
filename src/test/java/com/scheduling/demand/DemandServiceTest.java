package com.scheduling.demand;

import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;
import com.scheduling.domain.TrafficEntry;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DemandServiceTest {

    private static final String[] BUCKETS = {
            "08:00-09:00", "09:00-10:00", "10:00-11:00", "11:00-12:00",
            "12:00-13:00", "13:00-14:00", "14:00-15:00", "15:00-16:00"
    };
    private static final LocalDate FIRST_MONDAY = LocalDate.of(2026, 7, 27);
    private static final LocalDate WEEK_START = LocalDate.of(2026, 8, 24);

    private final DemandService service = new DemandService();

    private final Shift morning = new Shift("morning", "早班",
            LocalTime.of(8, 0), LocalTime.of(16, 0), false, orderedWeights("收银", 2, "主管", 1));
    private final Shift night = new Shift("night", "夜班",
            LocalTime.of(22, 0), LocalTime.of(6, 0), true, Map.of("收银", 1));

    @Test
    void slotCountsMatchPerSkillSplit() {
        List<TrafficEntry> traffic = traffic(100);

        List<ShiftSlot> slots = service.plan(traffic, List.of(morning), WEEK_START, 20);

        // 8 buckets × 100 客流 = 800 → ceil(800/20) = 40；40 × 7 天 = 280 槽。
        assertThat(slots).hasSize(280);
        assertThat(countBySkill(slots, "收银")).isEqualTo(189); // round(40×2/3)=27 × 7
        assertThat(countBySkill(slots, "主管")).isEqualTo(91);  // round(40×1/3)=13 × 7
    }

    @Test
    void sameInputProducesIdenticalResult() {
        List<TrafficEntry> traffic = traffic(100);
        List<Shift> shifts = List.of(morning, night);

        List<String> first = describe(service.plan(traffic, shifts, WEEK_START, 20));
        List<String> second = describe(service.plan(traffic, shifts, WEEK_START, 20));

        assertThat(second).isEqualTo(first);
    }

    @Test
    void moreTrafficNeverDecreasesSlotCount() {
        List<TrafficEntry> base = traffic(100);
        List<TrafficEntry> increased = traffic(120);

        int baseCount = service.plan(base, List.of(morning), WEEK_START, 20).size();
        int increasedCount = service.plan(increased, List.of(morning), WEEK_START, 20).size();

        assertThat(increasedCount).isGreaterThanOrEqualTo(baseCount);
    }

    @Test
    void zeroTrafficProducesNoSlots() {
        assertThat(service.plan(traffic(0), List.of(morning, night), WEEK_START, 20)).isEmpty();
    }

    @Test
    void crossMidnightShiftCoversMidnightEndingBucket() {
        // "23:00-00:00" 的结束时间必须归一化到 1440，否则夜班（22:00-06:00）会漏掉该小时客流。
        List<TrafficEntry> traffic = new ArrayList<>();
        for (int week = 0; week < 4; week++) {
            for (int day = 0; day < 7; day++) {
                LocalDate date = FIRST_MONDAY.plusDays(week * 7L + day);
                traffic.add(new TrafficEntry(date, "23:00-00:00", 100));
            }
        }

        List<ShiftSlot> slots = service.plan(traffic, List.of(night), WEEK_START, 20);

        // 预测 100 → ceil(100/20)=5；5 × 7 天 = 35 槽。
        assertThat(slots).hasSize(35);
    }

    private List<TrafficEntry> traffic(int baseCount) {
        List<TrafficEntry> entries = new ArrayList<>();
        for (int week = 0; week < 4; week++) {
            for (int day = 0; day < 7; day++) {
                LocalDate date = FIRST_MONDAY.plusDays(week * 7L + day);
                for (String bucket : BUCKETS) {
                    entries.add(new TrafficEntry(date, bucket, baseCount));
                }
            }
        }
        return entries;
    }

    private long countBySkill(List<ShiftSlot> slots, String skill) {
        return slots.stream().filter(s -> s.getSkill().equals(skill)).count();
    }

    private List<String> describe(List<ShiftSlot> slots) {
        return slots.stream()
                .map(s -> s.getDate() + "|" + s.getShift().id() + "|" + s.getSkill()
                        + "|" + s.getStartAt() + "|" + s.getEndAt())
                .toList();
    }

    private Map<String, Integer> orderedWeights(String k1, int v1, String k2, int v2) {
        Map<String, Integer> weights = new LinkedHashMap<>();
        weights.put(k1, v1);
        weights.put(k2, v2);
        return weights;
    }
}
