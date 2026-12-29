package com.calorie.tracker.api.dto;

/** Keeps floating point noise such as 27.900000000000002 out of JSON responses. */
final class Rounding {

    private Rounding() {
    }

    static double toOneDecimal(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
