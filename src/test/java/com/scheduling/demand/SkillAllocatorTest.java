package com.scheduling.demand;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SkillAllocatorTest {

    private final SkillAllocator allocator = new SkillAllocator();

    @Test
    void splitsTotalByRelativeWeights() {
        Map<String, Integer> weights = orderedWeights("A", 2, "B", 1);

        Map<String, Integer> result = allocator.allocate(10, weights);

        assertThat(result).containsExactlyInAnyOrderEntriesOf(Map.of("A", 7, "B", 3));
    }

    @Test
    void positiveWeightThatRoundsToZeroGetsAtLeastOne() {
        Map<String, Integer> weights = orderedWeights("A", 1, "B", 9);

        Map<String, Integer> result = allocator.allocate(1, weights);

        assertThat(result).containsExactlyInAnyOrderEntriesOf(Map.of("A", 1, "B", 1));
        // 有意为之：配比为正的技能至少 1 人，因此 Σcount 可能大于 total（此处 2 > 1）。
        assertThat(result.values().stream().mapToInt(Integer::intValue).sum()).isEqualTo(2);
    }

    @Test
    void zeroWeightSkillGetsZero() {
        Map<String, Integer> weights = orderedWeights("A", 2, "B", 0);

        Map<String, Integer> result = allocator.allocate(4, weights);

        assertThat(result).containsExactlyInAnyOrderEntriesOf(Map.of("A", 4, "B", 0));
    }

    @Test
    void zeroTotalWeightGivesEmptyMap() {
        assertThat(allocator.allocate(5, Map.of())).isEmpty();
        assertThat(allocator.allocate(5, Map.of("A", 0, "B", 0))).isEmpty();
    }

    private Map<String, Integer> orderedWeights(String k1, int v1, String k2, int v2) {
        Map<String, Integer> weights = new LinkedHashMap<>();
        weights.put(k1, v1);
        weights.put(k2, v2);
        return weights;
    }
}
