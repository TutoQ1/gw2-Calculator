package org.example.demo.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Parses the three text fields used by the UI (gold, silver, copper) into a
 * {@link Coins} value. Empty fields are treated as zero so users only have to
 * fill the units they actually need.
 */
public final class CoinParser {

    private CoinParser() {
    }

    public static Coins parseParts(String gold, String silver, String copper) {
        BigDecimal goldValue = parseDecimal(gold, "gold");
        BigDecimal silverValue = parseDecimal(silver, "silver");
        BigDecimal copperValue = parseDecimal(copper, "copper");

        if (goldValue.signum() < 0 || silverValue.signum() < 0 || copperValue.signum() < 0) {
            throw new IllegalArgumentException("Amounts cannot be negative");
        }

        BigDecimal totalCopper = goldValue.multiply(BigDecimal.valueOf(Coins.COPPER_PER_GOLD))
                .add(silverValue.multiply(BigDecimal.valueOf(Coins.COPPER_PER_SILVER)))
                .add(copperValue);

        return toCoins(totalCopper);
    }

    public static Coins parseGold(String gold) {
        return parseParts(gold, "0", "0");
    }

    private static Coins toCoins(BigDecimal totalCopper) {
        try {
            BigDecimal exactCopper = totalCopper.setScale(0, RoundingMode.UNNECESSARY);
            return Coins.ofTotal(exactCopper.longValueExact());
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Amounts must be exact to the copper and not too large");
        }
    }

    private static BigDecimal parseDecimal(String raw, String field) {
        if (raw == null || raw.isBlank()) {
            return BigDecimal.ZERO;
        }

        String normalized = raw.trim().replace(',', '.');
        try {
            return new BigDecimal(normalized);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid " + field + " amount: " + raw);
        }
    }
}
