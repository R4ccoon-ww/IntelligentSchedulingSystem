package com.scheduling.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InputLoaderTest {

    private final InputLoader loader = new InputLoader();

    @Test
    void loadsFullSampleDirectory() {
        InputData data = loader.load(Path.of("src/test/resources/sample"));

        assertThat(data.employees()).hasSize(1);
        assertThat(data.leaves()).hasSize(1);
        assertThat(data.shifts()).hasSize(1);
        assertThat(data.traffic()).hasSize(2);

        assertThat(data.laborRules().maxDailyHours()).isEqualTo(10);
        assertThat(data.laborRules().maxWeeklyHours()).isEqualTo(40);
        assertThat(data.laborRules().maxConsecutiveDays()).isEqualTo(6);
        assertThat(data.laborRules().minRestHours()).isEqualTo(11);
        assertThat(data.laborRules().minRestDaysPerWeek()).isEqualTo(1);
    }

    @Test
    void throwsInputExceptionWhenFileMissing(@TempDir Path emptyDir) {
        assertThatThrownBy(() -> loader.load(emptyDir))
                .isInstanceOf(InputException.class);
    }
}
