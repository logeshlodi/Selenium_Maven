package io.github.logeshlodi.selenium.lesson00_cricket_worked_example;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/**
 * Step 1 of the worked example: test the scoreboard's arithmetic without a browser. Each row of
 * {@code data/cricket-batters.csv} is one batter, so one test method checks five batters.
 */
@DisplayName("Worked example, step 1: strike rate without a browser")
class StrikeRateTest {

    @ParameterizedTest(name = "{0}: {1} off {2} is {3}")
    @CsvFileSource(resources = "/data/cricket-batters.csv", numLinesToSkip = 1)
    @DisplayName("matches every batter on the scorecard")
    void matchesTheScorecard(String batter, int runs, int balls, String strikeRate) {
        assertThat(StrikeRate.of(runs, balls)).as(batter).hasToString(strikeRate);
    }

    @Test
    @DisplayName("is 0.0 before the first ball (no division by zero)")
    void zeroBalls() {
        assertThat(StrikeRate.of(0, 0)).hasToString("0.0");
    }

    @Test
    @DisplayName("is 200.0 for a six off every three balls")
    void boundaries() {
        assertThat(StrikeRate.of(12, 6)).hasToString("200.0");
    }

    @Test
    @DisplayName("refuses negative runs")
    void negativeRuns() {
        assertThatThrownBy(() -> StrikeRate.of(-1, 10)).isInstanceOf(IllegalArgumentException.class);
    }
}
