package ua.edu.nupp.kpp.server;

public class RiskCalculator {

    public static final double BASE_DELIVERY_HOURS = 24.0;
    public static final double MAX_DELAY_MINUTES = 120.0;
    public static final double MAX_DECLARED_VALUE = 5000.0;

    // F1 — рівень сервісу / терміновість доставки (0..100)
    public static double factor1(double plannedHours) {
        if (Double.isNaN(plannedHours) || Double.isInfinite(plannedHours) || plannedHours < 0) {
            throw new IllegalArgumentException("Planned hours must be non-negative");
        }
        double value = ((BASE_DELIVERY_HOURS - plannedHours) / BASE_DELIVERY_HOURS) * 100.0;
        return clampAndRound(value);
    }

    // F2 — величина затримки доставки (0..100)
    public static double factor2(double delayMinutes) {
        if (Double.isNaN(delayMinutes) || Double.isInfinite(delayMinutes) || delayMinutes < 0) {
            throw new IllegalArgumentException("Delay minutes must be non-negative");
        }
        double value = (delayMinutes / MAX_DELAY_MINUTES) * 100.0;
        return clampAndRound(value);
    }

    // F3 — чутливість вантажу на основі оголошеної вартості відправлення (0..100)
    public static double factor3(double declaredValue) {
        if (Double.isNaN(declaredValue) || Double.isInfinite(declaredValue) || declaredValue < 0) {
            throw new IllegalArgumentException("Declared value must be non-negative");
        }
        double value = (declaredValue / MAX_DECLARED_VALUE) * 100.0;
        return clampAndRound(value);
    }

    // Інтегральний показник I = 0.40*F1 + 0.35*F2 + 0.25*F3
    public static double calculate(double f1, double f2, double f3) {
        check(f1);
        check(f2);
        check(f3);

        double result = (0.40 * f1) + (0.35 * f2) + (0.25 * f3);
        return Math.round(result * 100.0) / 100.0;
    }

    private static double clampAndRound(double value) {
        double clamped = Math.max(0.0, Math.min(100.0, value));
        return Math.round(clamped * 100.0) / 100.0;
    }

    private static void check(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0 || value > 100.0) {
            throw new IllegalArgumentException("Factor must be in range 0..100");
        }
    }
}