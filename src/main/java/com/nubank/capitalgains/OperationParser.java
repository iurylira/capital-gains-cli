package com.nubank.capitalgains;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OperationParser {
    public static List<Operation> parseJsonArray(String operationArrayStr) {

        if (!operationArrayStr.startsWith("[") || !operationArrayStr.endsWith("]")) {
            throw new IllegalArgumentException("Input must be a JSON array.");
        }

        var content = operationArrayStr.substring(1, operationArrayStr.length() - 1).trim();
        if (content.isEmpty())
            return List.of();

        var objects = content.split("},\\s*\\{");
        var operations = new ArrayList<Operation>();

        for (String obj : objects) {
            var clean = obj.replace("{", "").replace("}", "").trim();

            OperationType operationType = null;
            BigDecimal unitCost = null;
            int quantity = 0;

            var fields = clean.split(",\\s*");
            for (String field : fields) {
                var kv = field.split(":", 2);
                if (kv.length < 2)
                    continue;

                var key = kv[0].trim().replaceAll("\"", "");
                var value = kv[1].trim().replaceAll("\"", "");

                switch (key) {
                    case "operation" -> operationType = OperationType.fromString(value);
                    case "unit-cost" -> unitCost = new BigDecimal(value);
                    case "quantity" -> quantity = Integer.parseInt(value);
                }
            }
            operations.add(new Operation(operationType, unitCost, quantity));
        }

        return operations;
    }
}
