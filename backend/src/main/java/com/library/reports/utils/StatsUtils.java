package com.library.reports.utils;

public class StatsUtils {

    private StatsUtils() {
        // Evitar instanciación
    }

    /**
     * Calcula porcentaje, devuelve 0 si total es 0
     */
    public static double calculatePercentage(long part, long total) {
        if (total == 0) return 0;
        return (part * 100.0) / total;
    }

    /**
     * Redondea a n decimales
     */
    public static double round(double value, int decimals) {
        double factor = Math.pow(10, decimals);
        return Math.round(value * factor) / factor;
    }

}
