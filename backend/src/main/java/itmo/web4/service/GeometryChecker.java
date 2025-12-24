package itmo.web4.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public final class GeometryChecker {

    private static final MathContext MC = new MathContext(34, RoundingMode.HALF_UP); // ~decimal128

    private GeometryChecker() {
    }

    public static boolean isInside(BigDecimal x, BigDecimal y, BigDecimal r) {
        if (r.signum() == 0) {
            return x.compareTo(BigDecimal.ZERO) == 0 && y.compareTo(BigDecimal.ZERO) == 0;
        }

        if (r.signum() < 0) {
            x = x.negate();
            y = y.negate();
            r = r.abs();
        }

        BigDecimal halfR = r.divide(BigDecimal.valueOf(2), MC);

        boolean inRectangle = between(x, r.negate(), BigDecimal.ZERO)
                && between(y, r.negate(), BigDecimal.ZERO);

        boolean inCircle = x.compareTo(BigDecimal.ZERO) >= 0
                && y.compareTo(BigDecimal.ZERO) <= 0
                && x.pow(2, MC).add(y.pow(2, MC), MC).compareTo(halfR.pow(2, MC)) <= 0;

        boolean inTriangle = x.compareTo(BigDecimal.ZERO) >= 0
                && y.compareTo(BigDecimal.ZERO) >= 0
                && y.compareTo(r.subtract(x.multiply(BigDecimal.valueOf(2), MC), MC)) <= 0;

        return inRectangle || inCircle || inTriangle;
    }

    private static boolean between(BigDecimal value, BigDecimal min, BigDecimal max) {
        return value.compareTo(min) >= 0 && value.compareTo(max) <= 0;
    }
}

