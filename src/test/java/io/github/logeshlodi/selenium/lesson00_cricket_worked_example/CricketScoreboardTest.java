package io.github.logeshlodi.selenium.lesson00_cricket_worked_example;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Steps 2 to 5 of the worked example: the live scoreboard in a real browser. Each test opens a
 * fresh copy of the page, so the tests do not depend on each other's balls.
 */
@BrowserTest
@DisplayName("Worked example, steps 2 to 5: the live cricket scoreboard")
class CricketScoreboardTest {

    private ScoreboardPage scoreboard;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        scoreboard = new ScoreboardPage(driver).open(site.url("cricket-scoreboard.html"));
    }

    @Test
    @Tag("smoke")
    @DisplayName("step 2: shows the score, the overs and what the chase needs")
    void showsTheScore() {
        assertThat(scoreboard.score()).isEqualTo("CHE 182/3");
        assertThat(scoreboard.overs()).isEqualTo("(32.0 ov)");
        assertThat(scoreboard.need()).isEqualTo("Need 69 runs from 108 balls");
    }

    @Test
    @DisplayName("step 3: a FOUR off the next ball updates the score after a wait")
    void nextBallIsAFour() {
        scoreboard.bowlNextBall();

        assertThat(scoreboard.score()).isEqualTo("CHE 186/3");
        assertThat(scoreboard.overs()).isEqualTo("(32.1 ov)");
        assertThat(scoreboard.need()).isEqualTo("Need 65 runs from 107 balls");
        assertThat(scoreboard.latestCommentary()).isEqualTo("32.1 Pillai to Iyer, FOUR");
        assertThat(scoreboard.battingCell("Rohan Iyer", "R")).isEqualTo("68");
        assertThat(scoreboard.battingCell("Rohan Iyer", "4s")).isEqualTo("8");
    }

    @Test
    @DisplayName("step 3: a single swaps the batters, so the next ball is to the other end")
    void singleSwapsStrike() {
        scoreboard.bowlNextBall().bowlNextBall().bowlNextBall();

        assertThat(scoreboard.score()).isEqualTo("CHE 187/3");
        assertThat(scoreboard.latestCommentary()).isEqualTo("32.3 Pillai to Nair, no run");
        assertThat(scoreboard.battingCell("Kabir Nair", "B")).isEqualTo("38");
    }

    @ParameterizedTest(name = "{0}: {1} runs off {2} balls")
    @CsvFileSource(resources = "/data/cricket-batters.csv", numLinesToSkip = 1)
    @DisplayName("step 4: every batter on the card matches the test data")
    void battingCardMatchesTheData(String batter, String runs, String balls, String strikeRate) {
        assertThat(scoreboard.battingCell(batter, "R")).isEqualTo(runs);
        assertThat(scoreboard.battingCell(batter, "B")).isEqualTo(balls);
        assertThat(scoreboard.battingCell(batter, "SR")).isEqualTo(strikeRate);
    }

    @Test
    @DisplayName("step 5: the drop-down shows the other team's squad")
    void showsTheOtherSquad() {
        assertThat(scoreboard.squadOf("Mumbai Mavericks"))
                .hasSize(5)
                .contains("Sanjay Pillai")
                .doesNotContain("Rohan Iyer");
    }
}
