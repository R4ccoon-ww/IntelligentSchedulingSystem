package com.scheduling.validator;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ScoreBreakdownTest {

    @Test
    void hardScoreIsWeightedSumOfHardViolations() {
        ScoreBreakdown breakdown = new ScoreBreakdown(2, 1, 0, 0, 3, 4, 2, 5);

        assertThat(breakdown.hardScore())
                .isEqualTo(2 * 100 + 1 * 1000 + 0 * 100000 + 0 * 10000 + 3 * 10);
        assertThat(breakdown.hardScore()).isEqualTo(1230);
    }

    @Test
    void softScoreIsS1PlusS2MinusS3() {
        ScoreBreakdown breakdown = new ScoreBreakdown(0, 0, 0, 0, 0, 4, 2, 5);

        assertThat(breakdown.softScore()).isEqualTo(4 + 2 - 5);
        assertThat(breakdown.softScore()).isEqualTo(1);
    }

    @Test
    void perConstraintMapExposesEveryConstraint() {
        ScoreBreakdown breakdown = new ScoreBreakdown(2, 1, 0, 0, 3, 4, 2, 5);

        Map<String, Integer> map = breakdown.perConstraint();
        assertThat(map).containsEntry("H1", 2)
                .containsEntry("H2", 1)
                .containsEntry("H3", 0)
                .containsEntry("H4", 0)
                .containsEntry("H5", 3)
                .containsEntry("S1", 4)
                .containsEntry("S2", 2)
                .containsEntry("S3", 5);
    }

    @Test
    void toTextRendersHardAndSoftFormulas() {
        ScoreBreakdown breakdown = new ScoreBreakdown(2, 1, 0, 0, 3, 4, 2, 5);

        String text = breakdown.toText();
        assertThat(text).contains("硬分 = 2×100 + 1×1000 + 0×100000 + 0×10000 + 3×10 = 1230");
        assertThat(text).contains("软分 = 4 + 2 - 5 = 1");
    }
}
