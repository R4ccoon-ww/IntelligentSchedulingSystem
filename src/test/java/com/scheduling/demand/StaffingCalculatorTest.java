package com.scheduling.demand;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StaffingCalculatorTest {

    private final StaffingCalculator calculator = new StaffingCalculator();

    @Test
    void zeroTrafficNeedsZeroStaff() {
        assertThat(calculator.headcount(0, 20)).isZero();
    }

    @Test
    void exactlyOneCapacityUnitNeedsOneStaff() {
        assertThat(calculator.headcount(20, 20)).isEqualTo(1);
    }

    @Test
    void justOverCapacityRoundsUp() {
        assertThat(calculator.headcount(21, 20)).isEqualTo(2);
    }

    @Test
    void fractionNeedsOneStaff() {
        assertThat(calculator.headcount(1, 20)).isEqualTo(1);
    }

    @Test
    void exactMultipleCapacity() {
        assertThat(calculator.headcount(40, 20)).isEqualTo(2);
    }

    @Test
    void nonPositiveCapacityIsRejected() {
        assertThatThrownBy(() -> calculator.headcount(100, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
