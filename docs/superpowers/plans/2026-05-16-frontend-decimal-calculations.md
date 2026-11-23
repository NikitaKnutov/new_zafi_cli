# Frontend Decimal Calculations Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Replace browser-side monetary `Number` arithmetic with shared decimal string arithmetic.

**Architecture:** Add one focused static utility, `MoneyDecimal`, backed by `BigInt` coefficient/scale pairs. Keep formatting in `MoneyFormat`, but route calculations in conversion and output commission templates through `MoneyDecimal`.

**Tech Stack:** Spring Boot, Freemarker, legacy static JavaScript, jQuery, Node for static JS tests.

---

### Task 1: Decimal Utility

**Files:**
- Create: `src/main/resources/assets/js/core/money-decimal.js`
- Create: `src/test/js/money-decimal.test.js`
- Modify: `src/main/resources/templates/layout/main.ftl`

- [x] Write a failing Node test that loads `money-decimal.js` and expects `MoneyDecimal.of("1.005").round(2).toPlainString(2, 2)` to return `"1.01"`.
- [x] Run `node src/test/js/money-decimal.test.js` and confirm it fails because `money-decimal.js` is missing.
- [x] Implement `MoneyDecimal` parsing, arithmetic, half-up rounding, and formatting.
- [x] Include `money-decimal.js` after `money-format.js` in `layout/main.ftl`.
- [x] Run the Node test and confirm it passes.

### Task 2: Conversion Calculations

**Files:**
- Modify: `src/main/resources/templates/conversion/conversion.ftl`
- Modify: `src/main/resources/templates/conversion/conversionClient.ftl`
- Modify: `src/main/resources/templates/conversion/edit.ftl`
- Modify: `src/main/resources/templates/conversion/view.ftl`
- Modify: `src/test/js/money-decimal.test.js`

- [x] Add conversion tests mirroring `ConversionCommissionCalculatorTest` values.
- [x] Run the JS test and confirm conversion tests fail before template migration helper behavior is complete.
- [x] Replace duplicated inline BigInt and `Number` conversion formulas with `MoneyDecimal.calculateConversionResult`.
- [x] Keep existing commission-source visibility and select behavior unchanged.
- [x] Run the JS test and confirm conversion cases pass.

### Task 3: Output Commission Calculations

**Files:**
- Modify: `src/main/resources/templates/output/edit.ftl`
- Modify: `src/main/resources/templates/crypto/output/edit.ftl`
- Modify: `src/test/js/money-decimal.test.js`

- [x] Add output commission tests for percent calculation, debit/credit totals, broker commission, other commission, total commission, and total sum.
- [x] Run the JS test and confirm the new tests fail before output helpers exist.
- [x] Add `MoneyDecimal.calculateOutputTotals`.
- [x] Update bank output to format final totals at scale `2`.
- [x] Update crypto output to format final totals at scale `8`.
- [x] Run the JS test and confirm output cases pass.

### Task 4: Verification

**Files:**
- Modify: `docs/api.md`

- [x] Update frontend money documentation to mention `MoneyDecimal`.
- [x] Run `node src/test/js/money-decimal.test.js`.
- [x] Run `mvn test`.
- [x] Review `rg -n "MoneyFormat\\.parseDecimal|Number\\(|toFixed|Math\\.round" src/main/resources/templates src/main/resources/assets/js/core -g '!**/*.min.js'` and verify remaining matches are not monetary calculations.
