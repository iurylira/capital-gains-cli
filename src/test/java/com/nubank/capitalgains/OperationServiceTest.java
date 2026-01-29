package com.nubank.capitalgains;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class OperationServiceTest {

    private static BigDecimal bd(String v) {
        return new BigDecimal(v).setScale(2);
    }

    private static void assertTaxes(List<Map<String, BigDecimal>> result, String... expected) {
        assertEquals(expected.length, result.size(), "result size");
        for (int i = 0; i < expected.length; i++) {
            BigDecimal actual = result.get(i).get("tax");
            BigDecimal exp = bd(expected[i]);
            assertEquals(exp, actual, "tax at index " + i);
        }
    }

    @Test
    void case1_all_no_tax_due_to_amounts() {
        List<Operation> ops = Arrays.asList(
                new Operation(OperationType.BUY, new BigDecimal("10.00"), 100),
                new Operation(OperationType.SELL, new BigDecimal("15.00"), 50),
                new Operation(OperationType.SELL, new BigDecimal("15.00"), 50)
        );

        List<Map<String, BigDecimal>> res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "0.00");
    }

    @Test
    void case2_profit_then_loss() {
        List<Operation> ops = Arrays.asList(
                new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
                new Operation(OperationType.SELL, new BigDecimal("20.00"), 5000),
                new Operation(OperationType.SELL, new BigDecimal("5.00"), 5000)
        );

        List<Map<String, BigDecimal>> res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "10000.00", "0.00");
    }

    @Test
    void case3_loss_then_profit_after_deduction() {
        List<Operation> ops = Arrays.asList(
                new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
                new Operation(OperationType.SELL, new BigDecimal("5.00"), 5000),
                new Operation(OperationType.SELL, new BigDecimal("20.00"), 3000)
        );

        List<Map<String, BigDecimal>> res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "1000.00");
    }

    @Test
    void case4_average_price_no_profit() {
        List<Operation> ops = Arrays.asList(
                new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
                new Operation(OperationType.BUY, new BigDecimal("25.00"), 5000),
                new Operation(OperationType.SELL, new BigDecimal("15.00"), 10000)
        );

        List<Map<String, BigDecimal>> res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "0.00");
    }

    @Test
    void case5_subsequent_profit_after_balanced_sell() {
        List<Operation> ops = Arrays.asList(
                new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
                new Operation(OperationType.BUY, new BigDecimal("25.00"), 5000),
                new Operation(OperationType.SELL, new BigDecimal("15.00"), 10000),
                new Operation(OperationType.SELL, new BigDecimal("25.00"), 5000)
        );

        List<Map<String, BigDecimal>> res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "0.00", "10000.00");
    }

    @Test
    void case6_multiple_sells_losses_and_final_tax() {
        List<Operation> ops = Arrays.asList(
                new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
                new Operation(OperationType.SELL, new BigDecimal("2.00"), 5000),
                new Operation(OperationType.SELL, new BigDecimal("20.00"), 2000),
                new Operation(OperationType.SELL, new BigDecimal("20.00"), 2000),
                new Operation(OperationType.SELL, new BigDecimal("25.00"), 1000)
        );

        List<Map<String, BigDecimal>> res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "0.00", "0.00", "3000.00");
    }

    @Test
    void case7_long_scenario_with_buys_and_sells() {
        List<Operation> ops = Arrays.asList(
                new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
                new Operation(OperationType.SELL, new BigDecimal("2.00"), 5000),
                new Operation(OperationType.SELL, new BigDecimal("20.00"), 2000),
                new Operation(OperationType.SELL, new BigDecimal("20.00"), 2000),
                new Operation(OperationType.SELL, new BigDecimal("25.00"), 1000),
                new Operation(OperationType.BUY, new BigDecimal("20.00"), 10000),
                new Operation(OperationType.SELL, new BigDecimal("15.00"), 5000),
                new Operation(OperationType.SELL, new BigDecimal("30.00"), 4350),
                new Operation(OperationType.SELL, new BigDecimal("30.00"), 650)
        );

        List<Map<String, BigDecimal>> res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "0.00", "0.00", "3000.00", "0.00", "0.00", "3700.00", "0.00");
    }

    @Test
    void case8_large_profits_multiple_sessions() {
        List<Operation> ops = Arrays.asList(
                new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
                new Operation(OperationType.SELL, new BigDecimal("50.00"), 10000),
                new Operation(OperationType.BUY, new BigDecimal("20.00"), 10000),
                new Operation(OperationType.SELL, new BigDecimal("50.00"), 10000)
        );

        List<Map<String, BigDecimal>> res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "80000.00", "0.00", "60000.00");
    }

    @Test
    void case9_mixed_small_large_operations() {
        List<Operation> ops = Arrays.asList(
                new Operation(OperationType.BUY, new BigDecimal("5000.00"), 10),
                new Operation(OperationType.SELL, new BigDecimal("4000.00"), 5),
                new Operation(OperationType.BUY, new BigDecimal("15000.00"), 5),
                new Operation(OperationType.BUY, new BigDecimal("4000.00"), 2),
                new Operation(OperationType.BUY, new BigDecimal("23000.00"), 2),
                new Operation(OperationType.SELL, new BigDecimal("20000.00"), 1),
                new Operation(OperationType.SELL, new BigDecimal("12000.00"), 10),
                new Operation(OperationType.SELL, new BigDecimal("15000.00"), 3)
        );

        List<Map<String, BigDecimal>> res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "0.00", "0.00", "0.00", "0.00", "1000.00", "2400.00");
    }

    @Test
    void exact_threshold_no_tax() {
        // sell total == 20000 -> no tax even if profit exists
        List<Operation> ops = Arrays.asList(
                new Operation(OperationType.BUY, new BigDecimal("50.00"), 400),
                new Operation(OperationType.SELL, new BigDecimal("100.00"), 200)
        );

        var res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00");
    }

    @Test
    void just_above_threshold_is_taxable() {
        // sell total == 20100 -> taxable
        List<Operation> ops = Arrays.asList(
                new Operation(OperationType.BUY, new BigDecimal("50.00"), 400),
                new Operation(OperationType.SELL, new BigDecimal("100.00"), 201)
        );

        var res = new OperationService().process(ops);
        // profit = (100-50)*201 = 10050 -> tax = 20% = 2010.00
        assertTaxes(res, "0.00", "2010.00");
    }

    @Test
    void loss_carry_forward_affects_future_taxable_sell() {
        // first sell produces a loss (total <= 20000, no tax) that must reduce future taxable profit
        List<Operation> ops = Arrays.asList(
                new Operation(OperationType.BUY, new BigDecimal("100.00"), 100),
                new Operation(OperationType.SELL, new BigDecimal("50.00"), 100),   // loss 5000, no tax
                new Operation(OperationType.BUY, new BigDecimal("100.00"), 100),
                new Operation(OperationType.SELL, new BigDecimal("250.00"), 100)   // profit 15000 - loss5000 = taxable 10000 -> tax 2000
        );

        var res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "0.00", "2000.00");
    }
}

