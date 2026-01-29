package com.nubank.capitalgains;


import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OperationParserTest {

    @Test
    void parseSimpleArray() {
        String input = "[{\"operation\":\"buy\",\"unit-cost\":10.00,\"quantity\":100}]";
        List<Operation> ops = OperationParser.parseJsonArray(input);
        assertEquals(1, ops.size());
        Operation op = ops.get(0);
        assertEquals(OperationType.BUY, op.operationType());
        assertEquals(new BigDecimal("10.00"), op.unitCost());
        assertEquals(100, op.quantity());
    }

    @Test
    void parseWithWhitespaceAndUnquotedNumbers() {
        String input = "[ { \"operation\" : \"sell\" , \"unit-cost\" : 15.5 , \"quantity\" : 50 } ]";
        List<Operation> ops = OperationParser.parseJsonArray(input);
        assertEquals(1, ops.size());
        Operation op = ops.get(0);
        assertEquals(OperationType.SELL, op.operationType());
        assertEquals(new BigDecimal("15.5"), op.unitCost());
        assertEquals(50, op.quantity());
    }

    @Test
    void missingFieldThrows() {
        String input = "[{\"operation\":\"buy\",\"unit-cost\":10.00}]";
        assertThrows(IllegalArgumentException.class, () -> OperationParser.parseJsonArray(input));
    }

    @Test
    void emptyArrayParsesToEmptyList() {
        String input = "[]";
        List<Operation> ops = OperationParser.parseJsonArray(input);
        assertTrue(ops.isEmpty());
    }
}
