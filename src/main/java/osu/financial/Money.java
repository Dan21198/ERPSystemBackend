package osu.financial;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {
    public static final int SCALE = 2;
    public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    private Money() {
    }

    public static BigDecimal zero() {
        return BigDecimal.ZERO.setScale(SCALE);
    }

    public static BigDecimal of(BigDecimal value) {
        return value == null ? zero() : value.setScale(SCALE, ROUNDING_MODE);
    }

    public static BigDecimal add(BigDecimal left, BigDecimal right) {
        return of(left).add(of(right)).setScale(SCALE, ROUNDING_MODE);
    }

    public static BigDecimal multiply(BigDecimal left, BigDecimal right) {
        return of(left).multiply(of(right)).setScale(SCALE, ROUNDING_MODE);
    }
}
