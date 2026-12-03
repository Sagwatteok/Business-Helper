package com.bizmate.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ReportProductSummary {
    private final ProductSalesSummary sales;
    private final BigDecimal estimatedCost;
    private final BigDecimal estimatedGrossProfit;
    private final BigDecimal estimatedMarginRate;

    public ReportProductSummary(ProductSalesSummary sales, Long estimatedUnitCost) {
        this.sales = sales;
        if (estimatedUnitCost == null) {
            estimatedCost = null;
            estimatedGrossProfit = null;
            estimatedMarginRate = null;
        } else {
            BigDecimal revenue = BigDecimal.valueOf(sales.getTotalAmount());
            estimatedCost = BigDecimal.valueOf(estimatedUnitCost).multiply(BigDecimal.valueOf(sales.getTotalQuantity()));
            estimatedGrossProfit = revenue.subtract(estimatedCost);
            estimatedMarginRate = revenue.signum() == 0 ? null : estimatedGrossProfit.movePointRight(2).divide(revenue, 1, RoundingMode.HALF_UP);
        }
    }

    public ProductSalesSummary getSales() {
        return sales;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public BigDecimal getEstimatedGrossProfit() {
        return estimatedGrossProfit;
    }

    public BigDecimal getEstimatedMarginRate() {
        return estimatedMarginRate;
    }
}
