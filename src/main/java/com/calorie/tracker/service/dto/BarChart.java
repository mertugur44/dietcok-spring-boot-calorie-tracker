package com.calorie.tracker.service.dto;

import java.util.ArrayList;
import java.util.List;

/** Geometry of a bar chart in SVG user units, so the template only has to draw it. */
public record BarChart(String title, String unit, Integer goal, double goalY, List<Bar> bars) {

    public static final int WIDTH = 640;
    public static final int HEIGHT = 220;
    public static final int PLOT_WIDTH = 560;
    public static final int BASELINE = 185;

    private static final int PLOT_TOP = 30;
    private static final int BAR_WIDTH = 24;
    private static final int CORNER_RADIUS = 4;

    /** A null value means that nothing was recorded, which is not the same as zero. */
    public record Entry(String label, String description, String link, Double value) {
    }

    public record Bar(String label, String description, String link, Double value, double centerX, double top,
            String path) {
    }

    public static BarChart of(String title, String unit, Integer goal, List<Entry> entries) {
        double highestValue = entries.stream().map(Entry::value).mapToDouble(value -> value == null ? 0 : value)
                .max().orElse(0);
        double scaleMax = Math.max(highestValue, goal == null ? 0 : goal);

        List<Bar> bars = new ArrayList<>();
        double slotWidth = (double) PLOT_WIDTH / entries.size();
        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            double centerX = round((i + 0.5) * slotWidth);
            double top = yOf(entry.value() == null ? 0 : entry.value(), scaleMax);
            bars.add(new Bar(entry.label(), entry.description(), entry.link(), entry.value(), centerX, top,
                    barPath(centerX, top)));
        }
        return new BarChart(title, unit, goal, yOf(goal == null ? 0 : goal, scaleMax), bars);
    }

    private static double yOf(double value, double scaleMax) {
        return scaleMax == 0 ? BASELINE : round(BASELINE - value / scaleMax * (BASELINE - PLOT_TOP));
    }

    /** Rounded at the top, square at the baseline. */
    private static String barPath(double centerX, double top) {
        double radius = Math.min(CORNER_RADIUS, BASELINE - top);
        double left = centerX - BAR_WIDTH / 2.0;
        return "M" + left + " " + BASELINE + "V" + (top + radius)
                + "q0 " + -radius + " " + radius + " " + -radius
                + "h" + (BAR_WIDTH - 2 * radius)
                + "q" + radius + " 0 " + radius + " " + radius
                + "V" + BASELINE + "Z";
    }

    private static double round(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
