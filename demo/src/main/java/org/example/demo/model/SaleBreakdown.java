package org.example.demo.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Result of selling a quantity of items on the Trading Post.
 */
public record SaleBreakdown(Coins unitPrice,
                            long quantity,
                            Coins gross,
                            Coins listingFee,
                            Coins exchangeFee,
                            Coins net) {

    public SaleBreakdown {
        Objects.requireNonNull(unitPrice, "unitPrice");
        Objects.requireNonNull(gross, "gross");
        Objects.requireNonNull(listingFee, "listingFee");
        Objects.requireNonNull(exchangeFee, "exchangeFee");
        Objects.requireNonNull(net, "net");
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
    }

    public BigDecimal netPerUnit() {
        return BigDecimal.valueOf(net.totalCopper())
                .divide(BigDecimal.valueOf(quantity), 2, RoundingMode.HALF_UP);
    }

    public boolean losesMoney() {
        return net.isNegative();
    }
}
