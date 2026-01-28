package com.nubank.capitalgains;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Main {
    private static final DecimalFormat df = new DecimalFormat("#0.0");

    public static void main(String[] args) {

        try {
            var reader = new BufferedReader(new InputStreamReader(System.in));

            while (true) {

                var line = reader.readLine();
                if (Objects.isNull(line) || line.equalsIgnoreCase("exit") || line.isBlank()) {
                    System.out.println("Exiting.");
                    break;
                }

                line = line.trim();

                var operations = OperationParser.parseJsonArray(line);
                var operationService = new OperationService();
                var calculatedTaxes = operationService.process(operations);
                System.out.println(printPrettyTaxes(calculatedTaxes));
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static String printPrettyTaxes(final List<Map<String, BigDecimal>> taxes) {
        var sb = new StringBuilder();
        sb.append("[");

        for (int i = 0; i < taxes.size(); i++) {
            var tax = taxes.get(i).get("tax");
            var formatted = df.format(tax);

            sb.append("{\"tax\":").append(formatted).append("}");
            if (i < taxes.size() - 1) sb.append(",");
        }
        sb.append("]");

        return sb.toString();
    }
}