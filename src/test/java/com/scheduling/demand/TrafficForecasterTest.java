package com.scheduling.demand;

import com.scheduling.domain.TrafficEntry;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TrafficForecasterTest {

    private final TrafficForecaster forecaster = new TrafficForecaster();

    @Test
    void forecastsAverageOfFourSameWeekdayBuckets() {
        LocalDate monday = LocalDate.of(2026, 7, 27);
        List<TrafficEntry> traffic = List.of(
                new TrafficEntry(monday, "08:00-09:00", 100),
                new TrafficEntry(monday.plusDays(7), "08:00-09:00", 110),
                new TrafficEntry(monday.plusDays(14), "08:00-09:00", 120),
                new TrafficEntry(monday.plusDays(21), "08:00-09:00", 130));

        LocalDate nextMonday = monday.plusDays(28);
        double forecast = forecaster.forecast(traffic, nextMonday, "08:00-09:00");

        assertThat(forecast).isEqualTo(115.0);
    }

    @Test
    void missingReferenceBucketCountsAsZero() {
        LocalDate monday = LocalDate.of(2026, 7, 27);
        List<TrafficEntry> traffic = List.of(
                new TrafficEntry(monday, "08:00-09:00", 100),
                new TrafficEntry(monday.plusDays(14), "08:00-09:00", 200));

        double forecast = forecaster.forecast(traffic, monday.plusDays(28), "08:00-09:00");

        assertThat(forecast).isEqualTo(75.0);
    }

    @Test
    void ignoresOtherWeekdaysAndOtherBuckets() {
        LocalDate monday = LocalDate.of(2026, 7, 27);
        List<TrafficEntry> traffic = List.of(
                new TrafficEntry(monday, "08:00-09:00", 100),
                new TrafficEntry(monday.plusDays(7), "08:00-09:00", 100),
                new TrafficEntry(monday.plusDays(14), "08:00-09:00", 100),
                new TrafficEntry(monday.plusDays(21), "08:00-09:00", 100),
                new TrafficEntry(monday.plusDays(1), "08:00-09:00", 999),
                new TrafficEntry(monday.plusDays(7), "09:00-10:00", 999));

        double forecast = forecaster.forecast(traffic, monday.plusDays(28), "08:00-09:00");

        assertThat(forecast).isEqualTo(100.0);
    }
}
