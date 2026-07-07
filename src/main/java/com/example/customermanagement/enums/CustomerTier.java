package com.example.customermanagement.enums;

import java.time.LocalDateTime;

public enum CustomerTier {
    BRONZE, SILVER, GOLD, PLATINUM;

    public static CustomerTier fromAnnualSpend(double annualSpend) {
        return fromAnnualSpend(annualSpend, null);
    }

    public static CustomerTier fromAnnualSpend(double annualSpend, LocalDateTime lastPurchaseAt) {
        if (annualSpend < 1_000) {
            return SILVER;
        }

        LocalDateTime now = LocalDateTime.now();
        if (annualSpend >= 10_000) {
            if (lastPurchaseAt != null && lastPurchaseAt.isAfter(now.minusMonths(6))) {
                return PLATINUM;
            }
            return GOLD;
        }

        if (annualSpend >= 1_000 && annualSpend < 10_000) {
            if (lastPurchaseAt != null && lastPurchaseAt.isAfter(now.minusMonths(12))) {
                return GOLD;
            }
            return SILVER;
        }

        return BRONZE;
    }
}
