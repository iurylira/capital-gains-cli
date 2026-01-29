package com.nubank.capitalgains;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class IntegrationTest {
    private static BigDecimal bd(String v) {
        return new BigDecimal(v).setScale(2, RoundingMode.HALF_UP);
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
    void case1() {
        String input = "[{ \"operation\" : \"buy\" , \"unit-cost\" : 10.00 , \"quantity\" : 100 },{ \"operation\" : \"sell\" , \"unit-cost\" : 15.00 , \"quantity\" : 50 },{ \"operation\" : \"sell\" , \"unit-cost\" : 15.00 , \"quantity\" : 50 }]";
        var ops = OperationParser.parseJsonArray(input);
        var res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "0.00");
    }

    @Test
    void case2() {
        String input = "[{ \"operation\" : \"buy\" , \"unit-cost\" : 10.00 , \"quantity\" : 10000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 20.00 , \"quantity\" : 5000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 5.00 , \"quantity\" : 5000 }]";
        var ops = OperationParser.parseJsonArray(input);
        var res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "10000.00", "0.00");
    }

    @Test
    void case3() {
        String input = "[{ \"operation\" : \"buy\" , \"unit-cost\" : 10.00 , \"quantity\" : 10000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 5.00 , \"quantity\" : 5000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 20.00 , \"quantity\" : 3000 }]";
        var ops = OperationParser.parseJsonArray(input);
        var res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "1000.00");
    }

    @Test
    void case4() {
        String input = "[{ \"operation\" : \"buy\" , \"unit-cost\" : 10.00 , \"quantity\" : 10000 },{ \"operation\" : \"buy\" , \"unit-cost\" : 25.00 , \"quantity\" : 5000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 15.00 , \"quantity\" : 10000 }]";
        var ops = OperationParser.parseJsonArray(input);
        var res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "0.00");
    }

    @Test
    void case5() {
        String input = "[{ \"operation\" : \"buy\" , \"unit-cost\" : 10.00 , \"quantity\" : 10000 },{ \"operation\" : \"buy\" , \"unit-cost\" : 25.00 , \"quantity\" : 5000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 15.00 , \"quantity\" : 10000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 25.00 , \"quantity\" : 5000 }]";
        var ops = OperationParser.parseJsonArray(input);
        var res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "0.00", "10000.00");
    }

    @Test
    void case6() {
        String input = "[{ \"operation\" : \"buy\" , \"unit-cost\" : 10.00 , \"quantity\" : 10000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 2.00 , \"quantity\" : 5000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 20.00 , \"quantity\" : 2000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 20.00 , \"quantity\" : 2000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 25.00 , \"quantity\" : 1000 }]";
        var ops = OperationParser.parseJsonArray(input);
        var res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "0.00", "0.00", "3000.00");
    }

    @Test
    void case7() {
        String input = "[{ \"operation\" : \"buy\" , \"unit-cost\" : 10.00 , \"quantity\" : 10000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 2.00 , \"quantity\" : 5000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 20.00 , \"quantity\" : 2000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 20.00 , \"quantity\" : 2000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 25.00 , \"quantity\" : 1000 },{ \"operation\" : \"buy\" , \"unit-cost\" : 20.00 , \"quantity\" : 10000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 15.00 , \"quantity\" : 5000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 30.00 , \"quantity\" : 4350 },{ \"operation\" : \"sell\" , \"unit-cost\" : 30.00 , \"quantity\" : 650 }]";
        var ops = OperationParser.parseJsonArray(input);
        var res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "0.00", "0.00", "3000.00", "0.00", "0.00", "3700.00", "0.00");
    }

    @Test
    void case8() {
        String input = "[{ \"operation\" : \"buy\" , \"unit-cost\" : 10.00 , \"quantity\" : 10000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 50.00 , \"quantity\" : 10000 },{ \"operation\" : \"buy\" , \"unit-cost\" : 20.00 , \"quantity\" : 10000 },{ \"operation\" : \"sell\" , \"unit-cost\" : 50.00 , \"quantity\" : 10000 }]";
        var ops = OperationParser.parseJsonArray(input);
        var res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "80000.00", "0.00", "60000.00");
    }

    @Test
    void case9() {
        String input = "[{ \"operation\" : \"buy\" , \"unit-cost\" : 5000.00 , \"quantity\" : 10 }, { \"operation\" : \"sell\" , \"unit-cost\" : 4000.00 , \"quantity\" : 5 },{ \"operation\" : \"buy\" , \"unit-cost\" : 15000.00 , \"quantity\" : 5 },{ \"operation\" : \"buy\" , \"unit-cost\" : 4000.00 , \"quantity\" : 2 },{ \"operation\" : \"buy\" , \"unit-cost\" : 23000.00 , \"quantity\" : 2 },{ \"operation\" : \"sell\" , \"unit-cost\" : 20000.00 , \"quantity\" : 1 },{ \"operation\" : \"sell\" , \"unit-cost\" : 12000.00 , \"quantity\" : 10 },{ \"operation\" : \"sell\" , \"unit-cost\" : 15000.00 , \"quantity\" : 3 }]";
        var ops = OperationParser.parseJsonArray(input);
        var res = new OperationService().process(ops);
        assertTaxes(res, "0.00", "0.00", "0.00", "0.00", "0.00", "0.00", "1000.00", "2400.00");
    }
}
