package com.nubank.capitalgains;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OperationService {
    public static final BigDecimal TAX_RATE = new BigDecimal("0.20");
    public static final BigDecimal NO_TAX_LIMIT_VALUE = new BigDecimal("20000.00");
    private int currentQuantity = 0;
    private BigDecimal weightedAveragePrice = BigDecimal.ZERO;
    private BigDecimal accumulatedLoss = BigDecimal.ZERO;

    public List<Map<String, BigDecimal>> process(final List<Operation> operations) {

        var result = new ArrayList<Map<String, BigDecimal>>();

        for (Operation op : operations) {
            var tax = BigDecimal.ZERO;

            switch (op.operationType()) {

                case BUY -> {
                    weightedAveragePrice = recalculateWeightedAverage(
                            weightedAveragePrice,
                            currentQuantity,
                            op.unitCost(),
                            op.quantity()
                    );
                    currentQuantity += op.quantity();
                }

                case SELL -> {
                    var totalOperationValue =
                            op.unitCost().multiply(BigDecimal.valueOf(op.quantity()));

                    var profit =
                            op.unitCost()
                                    .subtract(weightedAveragePrice)
                                    .multiply(BigDecimal.valueOf(op.quantity()));

                    // Loss
                    if (profit.compareTo(BigDecimal.ZERO) < 0) {
                        accumulatedLoss = accumulatedLoss.add(profit.abs());
                    }
                    // Profit
                    else if (totalOperationValue.compareTo(NO_TAX_LIMIT_VALUE) > 0) {

                        // Deduct past losses
                        if (accumulatedLoss.compareTo(BigDecimal.ZERO) > 0) {
                            var deduction = profit.min(accumulatedLoss);
                            profit = profit.subtract(deduction);
                            accumulatedLoss = accumulatedLoss.subtract(deduction);
                        }

                        if (profit.compareTo(BigDecimal.ZERO) > 0) {
                            tax = profit.multiply(TAX_RATE);
                        }
                    }

                    currentQuantity -= op.quantity();
                }
            }

            result.add(Map.of(
                    "tax", tax.setScale(2, RoundingMode.HALF_UP)
            ));
        }

        return result;
    }

    private BigDecimal recalculateWeightedAverage(final BigDecimal currentAvg, final int currentQty, final BigDecimal newPrice,
                                                  final int newQty) {

        if (currentQty == 0)
            return newPrice;

        var totalCost =
                currentAvg.multiply(BigDecimal.valueOf(currentQty))
                        .add(newPrice.multiply(BigDecimal.valueOf(newQty)));

        return totalCost.divide(
                BigDecimal.valueOf(currentQty + newQty),
                2,
                RoundingMode.HALF_UP
        );
    }
}
