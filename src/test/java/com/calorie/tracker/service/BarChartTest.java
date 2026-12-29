package com.calorie.tracker.service;

import com.calorie.tracker.service.dto.BarChart;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
class BarChartTest {

    @Test
    void shouldScaleBarsAndGoalToTheHighestValue() {
        BarChart chart = chart(1000, 2000.0, 500.0);

        assertThat(chart.bars()).extracting(BarChart.Bar::top).containsExactly(30.0, 146.3);
        assertThat(chart.goalY()).isEqualTo(107.5);
        assertThat(chart.bars()).extracting(BarChart.Bar::centerX).containsExactly(140.0, 420.0);
    }

    @Test
    void shouldKeepGoalInsideChartWhenAllValuesAreLower() {
        BarChart chart = chart(1000, 500.0);

        assertThat(chart.goalY()).isEqualTo(30.0);
        assertThat(chart.bars().get(0).top()).isEqualTo(107.5);
    }

    @Test
    void shouldDrawRoundedTopOnSquareBaseline() {
        assertThat(chart(null, 10.0).bars().get(0).path())
                .isEqualTo("M268.0 185V34.0q0 -4.0 4.0 -4.0h16.0q4.0 0 4.0 4.0V185Z");
    }

    @Test
    void shouldPlaceEmptyChartOnBaseline() {
        BarChart chart = chart(null, 0.0, null);

        assertThat(chart.bars()).extracting(BarChart.Bar::top).containsOnly(185.0);
        assertThat(chart.bars().get(1).value()).isNull();
    }

    private BarChart chart(Integer goal, Double... values) {
        return BarChart.of("Kalori", "kcal", goal, Arrays.stream(values)
                .map(value -> new BarChart.Entry("Pzt", "Pazartesi", "/day/2026-01-05", value)).toList());
    }
}
