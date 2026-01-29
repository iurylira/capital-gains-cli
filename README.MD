# Capital Gains CLI

Simple command-line application that calculates capital-gains tax for stock market operations according to the project
specification.

## What it does

- Reads one JSON array of operations per line from standard input (stdin). Each line is an independent simulation (state
  must not be carried across lines).
- Outputs one JSON array per input line to standard output (stdout). Each output array contains objects of the form
  `{ "tax": <value> }` with taxes for each operation in the input list.
- Business rules implemented:
    - Tax rate: 20% of taxable profit.
    - Use weighted average buy price when computing profit on sells.
    - Losses reduce future profits (carry-forward).
    - Operations with total amount (unit-cost × quantity) \<= `20000.00` are not taxed (and do not trigger deduction of
      profit from accumulated losses).
    - Taxes and monetary values are rounded to 2 decimals using `BigDecimal` with `RoundingMode.HALF_UP`.

## Requirements

- JDK 11+ (or the version configured in the project)
- Gradle (wrapper included: `./gradlew` / `gradlew.bat`)

## Build

From project root:

\`\`\`bash
./gradlew build
\`\`\`

## Run tests

\`\`\`bash
./gradlew test
\`\`\`

Test reports: `build/reports/tests/test/index.html`

## Run the CLI

After building you can run the `Main` class directly:

\`\`\`bash

# run with compiled classes

java -cp build/classes/java/main com.nubank.capitalgains.Main < operations.txt
\`\`\`

Input file `operations.txt` example (each array on its own line):

\`\`\`json
[{ "operation" : "buy" , "unit-cost" : 10.00 , "quantity" : 10000 },{ "operation" : "sell" , "unit-cost" : 20.00 , "quantity" : 5000 }]
[{ "operation" : "buy" , "unit-cost" : 20.00 , "quantity" : 10000 },{ "operation" : "sell" , "unit-cost" : 10.00 , "quantity" : 5000 }]
\`\`\`

Expected stdout:

\`\`\`json
[{ "tax" : 0.0 }, { "tax" : 10000.0 }]
[{ "tax" : 0.0 }, { "tax" : 0.0 }]
\`\`\`

Notes:

- The program expects a blank line at the end of stdin to terminate input processing.
- Each input line is processed independently; to avoid state leakage create a new `OperationService` per line or call a
  reset method.

## Project layout

- `src/main/java/com/nubank/capitalgains/` — main sources (`Main`, `Operation`, `OperationParser`, `OperationService`,
  `OperationType`)
- `src/test/java/com/nubank/capitalgains/` — unit and integration tests
- `build/` — compiled classes and test reports

## Known / recommended improvements

- If `OperationParser` is a fragile hand-rolled parser, consider using a JSON library (Jackson/Gson) for robust parsing.
- Ensure `OperationService` instance is fresh per input line.
- Made usage of GenAi to create few and only test cases.
