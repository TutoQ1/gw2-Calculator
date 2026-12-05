package org.example.demo.model;

import java.util.Objects;

/**
 * Immutable amount of Guild Wars 2 currency.
 *
 * <p>All math is performed on a single {@code long} copper total, which avoids the
 * precision problems of the old {@code double} based implementation. 1 gold is
 * 100 silver and 1 silver is 100 copper, so 1 gold is 10,000 copper.</p>
 */
public final class Coins implements Comparable<Coins> {

    public static final long COPPER_PER_SILVER = 100L;
    public static final long COPPER_PER_GOLD = 10_000L;
    public static final Coins ZERO = new Coins(0L);

    private final long totalCopper;

    private Coins(long totalCopper) {
        this.totalCopper = totalCopper;
    }

    public static Coins ofTotal(long totalCopper) {
        return totalCopper == 0 ? ZERO : new Coins(totalCopper);
    }

    public static Coins of(long gold, long silver, long copper) {
        long total = Math.addExact(
                Math.addExact(Math.multiplyExact(gold, COPPER_PER_GOLD),
                        Math.multiplyExact(silver, COPPER_PER_SILVER)),
                copper);
        return ofTotal(total);
    }

    public long totalCopper() {
        return totalCopper;
    }

    public boolean isNegative() {
        return totalCopper < 0;
    }

    public boolean isZero() {
        return totalCopper == 0;
    }

    public boolean isPositive() {
        return totalCopper > 0;
    }

    public Coins plus(Coins other) {
        Objects.requireNonNull(other, "other");
        return ofTotal(Math.addExact(totalCopper, other.totalCopper));
    }

    public Coins minus(Coins other) {
        Objects.requireNonNull(other, "other");
        return ofTotal(Math.subtractExact(totalCopper, other.totalCopper));
    }

    public Coins times(long factor) {
        return ofTotal(Math.multiplyExact(totalCopper, factor));
    }

    public Coins negate() {
        return ofTotal(Math.negateExact(totalCopper));
    }

    public Coins abs() {
        return isNegative() ? negate() : this;
    }

    public long goldPart() {
        return Math.abs(totalCopper) / COPPER_PER_GOLD;
    }

    public long silverPart() {
        return (Math.abs(totalCopper) % COPPER_PER_GOLD) / COPPER_PER_SILVER;
    }

    public long copperPart() {
        return Math.abs(totalCopper) % COPPER_PER_SILVER;
    }

    /**
     * Human readable value, for example {@code 1g 23s 45c}.
     */
    public String format() {
        return (isNegative() ? "-" : "") + goldPart() + "g " + silverPart() + "s " + copperPart() + "c";
    }

    @Override
    public int compareTo(Coins other) {
        return Long.compare(totalCopper, other.totalCopper);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Coins coins && totalCopper == coins.totalCopper;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(totalCopper);
    }

    @Override
    public String toString() {
        return format();
    }
}
