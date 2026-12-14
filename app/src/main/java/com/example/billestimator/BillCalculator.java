package com.example.billestimator;

import java.util.Locale;

/**
 * Semua logic pengiraan bil diletakkan di sini supaya mudah diuji dan diterangkan.
 *
 * Kadar block (sen/kWh):
 *   1   - 200  : 21.8
 *   201 - 300  : 33.4
 *   301 - 600  : 51.6
 *   601 - 1000 : 54.6
 */
public final class BillCalculator {

    public static final int MIN_UNIT = 1;
    public static final int MAX_UNIT = 1000;
    public static final float MIN_REBATE = 0f;
    public static final float MAX_REBATE = 5f;

    private static final double RATE_BLOCK_1 = 0.218; // RM per kWh
    private static final double RATE_BLOCK_2 = 0.334;
    private static final double RATE_BLOCK_3 = 0.516;
    private static final double RATE_BLOCK_4 = 0.546;

    private BillCalculator() {
    }

    /** Kira total charges (RM) berdasarkan block. */
    public static double totalCharges(int unit) {
        double total = 0;

        // Block 1: 200 kWh pertama
        total += Math.min(unit, 200) * RATE_BLOCK_1;

        // Block 2: 100 kWh seterusnya (201 - 300)
        if (unit > 200) {
            total += Math.min(unit - 200, 100) * RATE_BLOCK_2;
        }

        // Block 3: 300 kWh seterusnya (301 - 600)
        if (unit > 300) {
            total += Math.min(unit - 300, 300) * RATE_BLOCK_3;
        }

        // Block 4: baki unit (601 - 1000)
        if (unit > 600) {
            total += (unit - 600) * RATE_BLOCK_4;
        }

        return total;
    }

    /** Final cost = total - (total * rebate%) */
    public static double finalCost(double total, double rebatePercent) {
        return total - (total * rebatePercent / 100.0);
    }

    public static String formatRM(double amount) {
        return String.format(Locale.US, "RM %.2f", amount);
    }

    public static String formatPercent(double percent) {
        return String.format(Locale.US, "%.1f%%", percent);
    }
}
