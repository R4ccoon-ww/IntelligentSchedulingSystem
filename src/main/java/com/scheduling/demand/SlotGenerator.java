package com.scheduling.demand;

import com.scheduling.domain.Shift;
import com.scheduling.domain.ShiftSlot;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 槽位生成：把一个 (日期, 班次, 技能) 的所需人数拆成对应数量的 {@link ShiftSlot}。
 */
public class SlotGenerator {

    /** 递增槽位 id 计数器，保证同一生成器产出的所有槽位拥有唯一 {@link ShiftSlot#getId()}。 */
    private long nextId = 0L;

    /**
     * 生成 {@code count} 个槽位。
     *
     * @param date  班次归属日期（跨午夜班次取开始日）
     * @param shift 班次
     * @param skill 技能
     * @param count 所需人数
     * @return 槽位列表；跨午夜班次的 {@code endAt} 落在次日。
     */
    public List<ShiftSlot> generate(LocalDate date, Shift shift, String skill, int count) {
        LocalDateTime startAt = LocalDateTime.of(date, shift.start());
        LocalDate endDate = shift.crossesMidnight() ? date.plusDays(1) : date;
        LocalDateTime endAt = LocalDateTime.of(endDate, shift.end());

        List<ShiftSlot> slots = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            slots.add(new ShiftSlot(nextId++, date, shift, skill, startAt, endAt));
        }
        return slots;
    }
}
