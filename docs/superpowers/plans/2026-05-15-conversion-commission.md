# Conversion Commission Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add automatic `0%` conversion commission calculation, store it on `Conversion`, subtract it from the correct fiat side, and show it once in operation statements.

**Architecture:** Store conversion commission fields directly on `Conversion` and centralize all arithmetic in one backend calculator. `ConversionsService` uses the calculator for admin instant conversions and client request execution; `HistoryService` continues to create source and target ledger rows, with target rows using the net `resultSum`.

**Tech Stack:** Spring Boot 3.3.5, Java 17, Spring MVC, Spring Data JPA, QueryDSL, Flyway, FreeMarker, Apache POI, iText 5, JUnit 5, AssertJ, Mockito, Testcontainers PostgreSQL.

---

## Scope Check

The approved spec is one coherent feature: conversion commission calculation plus the minimum UI, reporting, validation, security, and documentation required to make that calculation trustworthy. It does not need to be split into separate specs.

## File Structure

- Create `src/main/resources/db/migration/V1/V1.1747350000__conversion_commission.sql`
  - Adds nullable commission columns to `conversion` and `conversion_aud`.
  - Adds a `CHECK` constraint for `commission_source`.

- Modify `src/main/java/kg/addtech/brokersclient/entity/Conversion.java`
  - Adds `commissionSum`, `commissionCurrency`, and `commissionSource`.

- Modify `src/main/java/kg/addtech/brokersclient/form/ConversionForm.java`
  - Adds raw `commissionSource` form field.
  - Adds display options for the fiat-to-fiat selector.
  - Copies commission source from an existing conversion in the edit/view constructor.

- Create `src/main/java/kg/addtech/brokersclient/service/ConversionCommissionCalculation.java`
  - Immutable return value for calculated net result and fee metadata.

- Create `src/main/java/kg/addtech/brokersclient/service/ConversionCommissionCalculator.java`
  - Owns direction normalization, formulas, percentage, and rounding.

- Modify `src/main/java/kg/addtech/brokersclient/service/ConversionsService.java`
  - Applies commission calculation on `exchange`, `exchangeClient`, and `execute`.
  - Adds guarded lookup methods for direct id routes.

- Modify `src/main/java/kg/addtech/brokersclient/service/HistoryService.java`
  - Fetches `conversion.commissionCurrency`.
  - Leaves source history as full debit and target history as net credit.

- Modify `src/main/java/kg/addtech/brokersclient/form/requisites/HistoryForm.java`
  - Adds formatted `commission` statement field.

- Modify `src/main/java/kg/addtech/brokersclient/validator/ConversionFormValidator.java`
  - Adds server-side validation for amount, rate, direction, currency type, and fiat-to-fiat commission source.

- Modify `src/main/java/kg/addtech/brokersclient/controller/web/ConversionController.java`
  - Stops binding `Conversion` directly from request ids.
  - Routes direct id handlers through guarded service lookup.

- Modify `src/main/java/kg/addtech/brokersclient/advice/ExceptionAdvice.java`
  - Maps access denial to HTTP 403 for controller-level guards.

- Modify FreeMarker templates:
  - `src/main/resources/templates/conversion/conversion.ftl`
  - `src/main/resources/templates/conversion/conversionClient.ftl`
  - `src/main/resources/templates/conversion/edit.ftl`
  - `src/main/resources/templates/conversion/view.ftl`
  - `src/main/resources/templates/expulsion/index.ftl`

- Modify reports:
  - `src/main/java/kg/addtech/brokersclient/service/report/ExpulsionExcelReportWriter.java`
  - `src/main/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriter.java`

- Modify translations:
  - `src/main/resources/translation/messages.properties`

- Modify docs:
  - `docs/domain-model.md`
  - `docs/api.md`

- Add or update tests:
  - `src/test/java/kg/addtech/brokersclient/service/ConversionCommissionCalculatorTest.java`
  - `src/test/java/kg/addtech/brokersclient/service/integration/ConversionsServiceIntegrationTest.java`
  - `src/test/java/kg/addtech/brokersclient/service/integration/HistoryServiceIntegrationTest.java`
  - `src/test/java/kg/addtech/brokersclient/form/requisites/HistoryFormTest.java`
  - `src/test/java/kg/addtech/brokersclient/service/report/ExpulsionExcelReportWriterTest.java`
  - `src/test/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriterTest.java`
  - `src/test/java/kg/addtech/brokersclient/controller/web/ConversionControllerTest.java`

---

### Task 1: Add Conversion Commission Persistence Shape

**Files:**
- Create: `src/main/resources/db/migration/V1/V1.1747350000__conversion_commission.sql`
- Modify: `src/main/java/kg/addtech/brokersclient/entity/Conversion.java`
- Modify: `src/main/java/kg/addtech/brokersclient/form/ConversionForm.java`
- Test: `src/test/java/kg/addtech/brokersclient/service/integration/ConversionsServiceIntegrationTest.java`

- [ ] **Step 1: Write the failing persistence test**

Append this test to `src/test/java/kg/addtech/brokersclient/service/integration/ConversionsServiceIntegrationTest.java`:

```java
    @Test
    void conversion_shouldPersistCommissionFields() {
        Conversion conversion = Conversion.builder()
                .currentCurrency(currency1)
                .targetCurrency(currency2)
                .sum(new BigDecimal("1000.00"))
                .exchangeRate(new BigDecimal("1.20000000"))
                .resultSum(new BigDecimal("1200.00000000"))
                .commissionSum(new BigDecimal("0.00"))
                .commissionCurrency(currency1)
                .commissionSource(kg.addtech.brokersclient.enumerated.ConversionType.CURRENT)
                .currentBankRequisites(bankRequisites1)
                .targetBankRequisites(bankRequisites2)
                .currentIsCrypto(false)
                .targetIsCrypto(false)
                .reverseExchangeRate(false)
                .marketRate(false)
                .status(commonReferenceRepository.findAll().stream()
                        .filter(r -> "EXECUTED".equals(r.getCode()))
                        .findFirst()
                        .orElseThrow())
                .type(kg.addtech.brokersclient.enumerated.ActionType.CONVERSION)
                .build();

        Conversion saved = conversionRepository.saveAndFlush(conversion);
        entityManager.clear();

        Conversion reloaded = conversionRepository.findById(saved.getId()).orElseThrow();

        assertThat(reloaded.getCommissionSum()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(reloaded.getCommissionCurrency().getId()).isEqualTo(currency1.getId());
        assertThat(reloaded.getCommissionSource())
                .isEqualTo(kg.addtech.brokersclient.enumerated.ConversionType.CURRENT);
    }
```

- [ ] **Step 2: Run the focused failing test**

Run:

```bash
mvn test -Dtest=ConversionsServiceIntegrationTest#conversion_shouldPersistCommissionFields
```

Expected: compilation fails because `Conversion` has no commission fields yet.

- [ ] **Step 3: Add the Flyway migration**

Create `src/main/resources/db/migration/V1/V1.1747350000__conversion_commission.sql`:

```sql
ALTER TABLE conversion
    ADD COLUMN IF NOT EXISTS commission_sum numeric(19, 8),
    ADD COLUMN IF NOT EXISTS commission_currency_id BIGINT REFERENCES ref_common_reference (id),
    ADD COLUMN IF NOT EXISTS commission_source varchar(50);

ALTER TABLE conversion_aud
    ADD COLUMN IF NOT EXISTS commission_sum numeric(19, 8),
    ADD COLUMN IF NOT EXISTS commission_currency_id BIGINT,
    ADD COLUMN IF NOT EXISTS commission_source varchar(50);

ALTER TABLE conversion
    ADD CONSTRAINT conversion_commission_source_check
        CHECK (commission_source IS NULL OR commission_source IN ('CURRENT', 'TARGET'));
```

- [ ] **Step 4: Add entity fields**

In `src/main/java/kg/addtech/brokersclient/entity/Conversion.java`, add imports:

```java
import kg.addtech.brokersclient.enumerated.ConversionType;
```

Add fields after `resultSum`:

```java
    @Column(precision = 19, scale = 8)
    BigDecimal commissionSum;

    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    CommonReference commissionCurrency;

    @Enumerated(EnumType.STRING)
    ConversionType commissionSource;
```

- [ ] **Step 5: Add form binding fields**

In `src/main/java/kg/addtech/brokersclient/form/ConversionForm.java`, add import:

```java
import kg.addtech.brokersclient.enumerated.ConversionType;
```

Add fields near `reverseExchangeRate`:

```java
    String commissionSource;

    Map<String, String> commissionSourceOptions = Map.of(
            ConversionType.CURRENT.name(), "Исходной суммы",
            ConversionType.TARGET.name(), "Полученной суммы");
```

In the `ConversionForm(Conversion conversion)` constructor, add:

```java
        this.commissionSource = conversion.getCommissionSource() != null
                ? conversion.getCommissionSource().name()
                : null;
```

- [ ] **Step 6: Run the persistence test**

Run:

```bash
mvn test -Dtest=ConversionsServiceIntegrationTest#conversion_shouldPersistCommissionFields
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 7: Commit Task 1**

Run:

```bash
git add src/main/resources/db/migration/V1/V1.1747350000__conversion_commission.sql src/main/java/kg/addtech/brokersclient/entity/Conversion.java src/main/java/kg/addtech/brokersclient/form/ConversionForm.java src/test/java/kg/addtech/brokersclient/service/integration/ConversionsServiceIntegrationTest.java
git commit -m "Add conversion commission persistence fields"
```

---

### Task 2: Build the Backend Commission Calculator

**Files:**
- Create: `src/main/java/kg/addtech/brokersclient/service/ConversionCommissionCalculation.java`
- Create: `src/main/java/kg/addtech/brokersclient/service/ConversionCommissionCalculator.java`
- Create: `src/test/java/kg/addtech/brokersclient/service/ConversionCommissionCalculatorTest.java`

- [ ] **Step 1: Write calculator tests**

Create `src/test/java/kg/addtech/brokersclient/service/ConversionCommissionCalculatorTest.java`:

```java
package kg.addtech.brokersclient.service;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.enumerated.ConversionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConversionCommissionCalculatorTest {

    private final ConversionCommissionCalculator calculator = new ConversionCommissionCalculator();
    private final CommonReference kgs = currency("KGS");
    private final CommonReference usd = currency("USD");
    private final CommonReference usdt = currency("USDT");

    @Test
    void fiatToCryptoDeductsCommissionFromSourceFiatBeforeExchange() {
        ConversionCommissionCalculation result = calculator.calculate(
                kgs, usdt,
                new BigDecimal("1000.00"),
                new BigDecimal("2.00000000"),
                false, true, false, null);

        assertThat(result.commissionSum()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(result.commissionCurrency()).isSameAs(kgs);
        assertThat(result.commissionSource()).isEqualTo(ConversionType.CURRENT);
        assertThat(result.resultSum()).isEqualByComparingTo(new BigDecimal("2000.00000000"));
    }

    @Test
    void cryptoToFiatDeductsCommissionFromTargetFiatAfterExchange() {
        ConversionCommissionCalculation result = calculator.calculate(
                usdt, kgs,
                new BigDecimal("2.00000000"),
                new BigDecimal("500.00000000"),
                true, false, false, ConversionType.CURRENT);

        assertThat(result.commissionSum()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(result.commissionCurrency()).isSameAs(kgs);
        assertThat(result.commissionSource()).isEqualTo(ConversionType.TARGET);
        assertThat(result.resultSum()).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    void fiatToFiatCanDeductCommissionFromSourceSide() {
        ConversionCommissionCalculation result = calculator.calculate(
                kgs, usd,
                new BigDecimal("1000.00"),
                new BigDecimal("0.50000000"),
                false, false, false, ConversionType.CURRENT);

        assertThat(result.commissionSum()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(result.commissionCurrency()).isSameAs(kgs);
        assertThat(result.commissionSource()).isEqualTo(ConversionType.CURRENT);
        assertThat(result.resultSum()).isEqualByComparingTo(new BigDecimal("500.00"));
    }

    @Test
    void fiatToFiatCanDeductCommissionFromTargetSide() {
        ConversionCommissionCalculation result = calculator.calculate(
                kgs, usd,
                new BigDecimal("1000.00"),
                new BigDecimal("0.50000000"),
                false, false, false, ConversionType.TARGET);

        assertThat(result.commissionSum()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(result.commissionCurrency()).isSameAs(usd);
        assertThat(result.commissionSource()).isEqualTo(ConversionType.TARGET);
        assertThat(result.resultSum()).isEqualByComparingTo(new BigDecimal("500.00"));
    }

    @Test
    void reverseExchangeRateUsesDivisionWithoutChangingCommissionSide() {
        ConversionCommissionCalculation result = calculator.calculate(
                kgs, usdt,
                new BigDecimal("1000.00"),
                new BigDecimal("4.00000000"),
                false, true, true, null);

        assertThat(result.commissionSum()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(result.commissionSource()).isEqualTo(ConversionType.CURRENT);
        assertThat(result.resultSum()).isEqualByComparingTo(new BigDecimal("250.00000000"));
    }

    @Test
    void cryptoToCryptoIsRejected() {
        assertThatThrownBy(() -> calculator.calculate(
                usdt, usdt,
                new BigDecimal("1.00000000"),
                new BigDecimal("1.00000000"),
                true, true, false, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Crypto to crypto conversion is not supported");
    }

    private CommonReference currency(String code) {
        CommonReference reference = new CommonReference();
        reference.setCode(code);
        reference.setTitle(code);
        return reference;
    }
}
```

- [ ] **Step 2: Run the focused failing test**

Run:

```bash
mvn test -Dtest=ConversionCommissionCalculatorTest
```

Expected: compilation fails because the calculator classes do not exist.

- [ ] **Step 3: Create the calculation record**

Create `src/main/java/kg/addtech/brokersclient/service/ConversionCommissionCalculation.java`:

```java
package kg.addtech.brokersclient.service;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.enumerated.ConversionType;

import java.math.BigDecimal;

public record ConversionCommissionCalculation(
        BigDecimal resultSum,
        BigDecimal commissionSum,
        CommonReference commissionCurrency,
        ConversionType commissionSource
) {
}
```

- [ ] **Step 4: Create the calculator**

Create `src/main/java/kg/addtech/brokersclient/service/ConversionCommissionCalculator.java`:

```java
package kg.addtech.brokersclient.service;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.enumerated.ConversionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Component
public class ConversionCommissionCalculator {

    private static final BigDecimal COMMISSION_RATE = new BigDecimal("0");
    private static final int FIAT_SCALE = 2;
    private static final int CRYPTO_SCALE = 8;
    private static final int DIVISION_SCALE = 16;

    public ConversionCommissionCalculation calculate(
            CommonReference currentCurrency,
            CommonReference targetCurrency,
            BigDecimal sourceAmount,
            BigDecimal rate,
            boolean currentIsCrypto,
            boolean targetIsCrypto,
            boolean reverseExchangeRate,
            ConversionType requestedCommissionSource) {

        requirePositive(sourceAmount, "sourceAmount");
        requirePositive(rate, "exchangeRate");

        if (currentIsCrypto && targetIsCrypto) {
            throw new IllegalArgumentException("Crypto to crypto conversion is not supported");
        }

        ConversionType commissionSource = normalizeCommissionSource(
                currentIsCrypto,
                targetIsCrypto,
                requestedCommissionSource);

        if (!currentIsCrypto && targetIsCrypto) {
            BigDecimal fee = fee(sourceAmount, false);
            BigDecimal netSource = sourceAmount.subtract(fee);
            BigDecimal result = exchange(netSource, rate, reverseExchangeRate)
                    .setScale(CRYPTO_SCALE, RoundingMode.HALF_UP);
            return new ConversionCommissionCalculation(result, fee, currentCurrency, ConversionType.CURRENT);
        }

        if (currentIsCrypto) {
            BigDecimal grossTarget = exchange(sourceAmount, rate, reverseExchangeRate);
            BigDecimal fee = fee(grossTarget, false);
            BigDecimal result = grossTarget.subtract(fee).setScale(FIAT_SCALE, RoundingMode.HALF_UP);
            return new ConversionCommissionCalculation(result, fee, targetCurrency, ConversionType.TARGET);
        }

        if (commissionSource == ConversionType.CURRENT) {
            BigDecimal fee = fee(sourceAmount, false);
            BigDecimal netSource = sourceAmount.subtract(fee);
            BigDecimal result = exchange(netSource, rate, reverseExchangeRate)
                    .setScale(FIAT_SCALE, RoundingMode.HALF_UP);
            return new ConversionCommissionCalculation(result, fee, currentCurrency, ConversionType.CURRENT);
        }

        BigDecimal grossTarget = exchange(sourceAmount, rate, reverseExchangeRate);
        BigDecimal fee = fee(grossTarget, false);
        BigDecimal result = grossTarget.subtract(fee).setScale(FIAT_SCALE, RoundingMode.HALF_UP);
        return new ConversionCommissionCalculation(result, fee, targetCurrency, ConversionType.TARGET);
    }

    public ConversionType normalizeCommissionSource(
            boolean currentIsCrypto,
            boolean targetIsCrypto,
            ConversionType requestedCommissionSource) {

        if (!currentIsCrypto && targetIsCrypto) {
            return ConversionType.CURRENT;
        }
        if (currentIsCrypto && !targetIsCrypto) {
            return ConversionType.TARGET;
        }
        if (!currentIsCrypto) {
            return Objects.requireNonNull(requestedCommissionSource, "commissionSource is required for fiat to fiat");
        }
        throw new IllegalArgumentException("Crypto to crypto conversion is not supported");
    }

    private BigDecimal exchange(BigDecimal amount, BigDecimal rate, boolean reverseExchangeRate) {
        if (reverseExchangeRate) {
            return amount.divide(rate, DIVISION_SCALE, RoundingMode.HALF_UP);
        }
        return amount.multiply(rate);
    }

    private BigDecimal fee(BigDecimal amount, boolean crypto) {
        return amount.multiply(COMMISSION_RATE)
                .setScale(crypto ? CRYPTO_SCALE : FIAT_SCALE, RoundingMode.HALF_UP);
    }

    private void requirePositive(BigDecimal value, String label) {
        if (value == null || value.signum() <= 0) {
            throw new IllegalArgumentException(label + " must be positive");
        }
    }
}
```

- [ ] **Step 5: Run the calculator tests**

Run:

```bash
mvn test -Dtest=ConversionCommissionCalculatorTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 6: Commit Task 2**

Run:

```bash
git add src/main/java/kg/addtech/brokersclient/service/ConversionCommissionCalculation.java src/main/java/kg/addtech/brokersclient/service/ConversionCommissionCalculator.java src/test/java/kg/addtech/brokersclient/service/ConversionCommissionCalculatorTest.java
git commit -m "Add conversion commission calculator"
```

---

### Task 3: Apply Commission in Conversion Service and History

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/service/ConversionsService.java`
- Modify: `src/main/java/kg/addtech/brokersclient/service/HistoryService.java`
- Modify: `src/test/java/kg/addtech/brokersclient/service/integration/ConversionsServiceIntegrationTest.java`

- [ ] **Step 1: Add integration tests for service behavior**

Append these focused tests to `ConversionsServiceIntegrationTest`:

```java
    @Test
    void exchange_fiatToCrypto_shouldDebitFullSourceAndCreditNetTarget() {
        ConversionForm form = buildBankForm(1000.0);
        form.setTargetIsCrypto(true);
        form.setResultSum("999999.99");
        form.setExchangeRate("2.0");

        conversionsService.exchange(form, testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);
        assertThat(conversion.getCommissionSum()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(conversion.getCommissionCurrency().getId()).isEqualTo(currency1.getId());
        assertThat(conversion.getCommissionSource()).isEqualTo(kg.addtech.brokersclient.enumerated.ConversionType.CURRENT);
        assertThat(conversion.getResultSum()).isEqualByComparingTo(new BigDecimal("2000.00000000"));

        List<History> histories = historyRepository.findByConversion(conversion);
        assertThat(histories).anySatisfy(h -> {
            assertThat(h.getConversionType()).isEqualTo(kg.addtech.brokersclient.enumerated.ConversionType.CURRENT);
            assertThat(h.getSum()).isEqualByComparingTo(new BigDecimal("-1000.0"));
        });
        assertThat(histories).anySatisfy(h -> {
            assertThat(h.getConversionType()).isEqualTo(kg.addtech.brokersclient.enumerated.ConversionType.TARGET);
            assertThat(h.getSum()).isEqualByComparingTo(new BigDecimal("2000.00000000"));
        });
    }

    @Test
    void execute_marketRateRequest_shouldComputeCommissionWhenRateIsResolved() {
        ConversionForm requestForm = buildBankForm(1000.0);
        requestForm.setMarketRate(true);
        requestForm.setExchangeRate(null);
        requestForm.setResultSum(null);
        requestForm.setCommissionSource("TARGET");

        conversionsService.exchangeClient(requestForm, testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);
        assertThat(conversion.getCommissionSum()).isNull();
        assertThat(conversion.getCommissionSource()).isEqualTo(kg.addtech.brokersclient.enumerated.ConversionType.TARGET);

        ConversionForm executeForm = buildBankForm(1000.0);
        executeForm.setExchangeRate("0.5");
        executeForm.setResultSum("1.00");
        executeForm.setCommissionSource("TARGET");

        conversionsService.execute(conversion, executeForm);
        entityManager.flush();
        entityManager.clear();

        Conversion executed = conversionRepository.findById(conversion.getId()).orElseThrow();
        assertThat(executed.getCommissionSum()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(executed.getResultSum()).isEqualByComparingTo(new BigDecimal("500.00"));
    }
```

- [ ] **Step 2: Run the focused failing tests**

Run:

```bash
mvn test -Dtest=ConversionsServiceIntegrationTest#exchange_fiatToCrypto_shouldDebitFullSourceAndCreditNetTarget,ConversionsServiceIntegrationTest#execute_marketRateRequest_shouldComputeCommissionWhenRateIsResolved
```

Expected: assertions fail because service still persists submitted `resultSum` and no commission data.

- [ ] **Step 3: Inject and apply the calculator**

In `ConversionsService`, add the constructor dependency:

```java
    ConversionCommissionCalculator commissionCalculator;
```

Add helper methods near the bottom of the class:

```java
    private void applyCommission(Conversion conversion, ConversionForm form, boolean deferIfRateMissing) {
        ConversionType requestedSource = parseCommissionSource(form.getCommissionSource());
        ConversionType normalizedSource = commissionCalculator.normalizeCommissionSource(
                form.getCurrentIsCrypto(),
                form.getTargetIsCrypto(),
                requestedSource);

        if (deferIfRateMissing && form.getExchangeRateAmount() == null) {
            conversion.setCommissionSource(normalizedSource);
            conversion.setCommissionSum(null);
            conversion.setCommissionCurrency(null);
            conversion.setResultSum(form.getResultSumAmount());
            return;
        }

        ConversionCommissionCalculation calculation = commissionCalculator.calculate(
                form.getCurrentCurrency(),
                form.getTargetCurrency(),
                form.getCurrentSumAmount(),
                form.getExchangeRateAmount(),
                form.getCurrentIsCrypto(),
                form.getTargetIsCrypto(),
                form.getReverseExchangeRate(),
                requestedSource);

        conversion.setResultSum(calculation.resultSum());
        conversion.setCommissionSum(calculation.commissionSum());
        conversion.setCommissionCurrency(calculation.commissionCurrency());
        conversion.setCommissionSource(calculation.commissionSource());
    }

    private ConversionType parseCommissionSource(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return ConversionType.valueOf(value);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
```

Add import:

```java
import kg.addtech.brokersclient.enumerated.ConversionType;
```

- [ ] **Step 4: Use the helper in create and execute flows**

In `exchange`, build the conversion as now, but call this before saving:

```java
        applyCommission(conversion, conversionForm, false);
        conversion = conversionRepository.save(conversion);
```

In `exchangeClient`, build the conversion as now, then call this before saving:

```java
        applyCommission(conversion, conversionForm, Boolean.TRUE.equals(conversionForm.getMarketRate()));
        conversionRepository.save(conversion);
```

In `execute`, after assigning all form fields and before saving, call:

```java
        applyCommission(conversion, form, false);
```

Keep `historyService.exchange(conversion, employee)` and `historyService.exchangeClientExecute(conversion, conversion.getCreatedBy())` after save as they are today, so history receives the recalculated `resultSum`.

- [ ] **Step 5: Fetch commission currency for statement mapping**

In `HistoryService.findHistoryForms`, add this join after the existing `conversion` fetch join:

```java
                .leftJoin(root.conversion.commissionCurrency).fetchJoin()
```

The query should include:

```java
                .leftJoin(root.conversion).fetchJoin()
                .leftJoin(root.conversion.commissionCurrency).fetchJoin()
```

- [ ] **Step 6: Run the service integration tests**

Run:

```bash
mvn test -Dtest=ConversionsServiceIntegrationTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 7: Commit Task 3**

Run:

```bash
git add src/main/java/kg/addtech/brokersclient/service/ConversionsService.java src/main/java/kg/addtech/brokersclient/service/HistoryService.java src/test/java/kg/addtech/brokersclient/service/integration/ConversionsServiceIntegrationTest.java
git commit -m "Apply commission during conversion flows"
```

---

### Task 4: Enforce Validation and Direct Route Access

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/validator/ConversionFormValidator.java`
- Modify: `src/main/java/kg/addtech/brokersclient/service/ConversionsService.java`
- Modify: `src/main/java/kg/addtech/brokersclient/controller/web/ConversionController.java`
- Modify: `src/main/java/kg/addtech/brokersclient/advice/ExceptionAdvice.java`
- Modify: `src/test/java/kg/addtech/brokersclient/controller/web/ConversionControllerTest.java`
- Modify: `src/test/java/kg/addtech/brokersclient/service/integration/ConversionsServiceIntegrationTest.java`

- [ ] **Step 1: Write controller guard tests**

Append these tests to `ConversionControllerTest`:

```java
    @Test
    void view_shouldLoadConversionThroughAccessibleLookup() {
        EmployeePrincipalDto principal = principal();
        kg.addtech.brokersclient.entity.Conversion conversion = new kg.addtech.brokersclient.entity.Conversion();
        when(conversionsService.findAccessibleById(99L, principal)).thenReturn(conversion);

        ModelAndView modelAndView = controller.view(principal, 99L);

        assertThat(modelAndView.getViewName()).isEqualTo("/conversion/view");
        verify(conversionsService).findAccessibleById(99L, principal);
    }

    @Test
    void executeGet_shouldUseAdminLookup() {
        EmployeePrincipalDto principal = principal();
        kg.addtech.brokersclient.entity.Conversion conversion = new kg.addtech.brokersclient.entity.Conversion();
        when(conversionsService.findAdminAccessibleById(42L, principal)).thenReturn(conversion);

        ModelAndView modelAndView = controller.edit(principal, 42L);

        assertThat(modelAndView.getViewName()).isEqualTo("/conversion/edit");
        verify(conversionsService).findAdminAccessibleById(42L, principal);
    }
```

- [ ] **Step 2: Run the focused failing controller tests**

Run:

```bash
mvn test -Dtest=ConversionControllerTest
```

Expected: compilation fails because controller methods still accept `Conversion` directly.

- [ ] **Step 3: Add direct-id tampering tests**

Append these tests and helper to `ConversionsServiceIntegrationTest`:

```java
    @Test
    void findAccessibleById_shouldHideAnotherClientsConversion() {
        conversionsService.exchangeClient(buildBankForm(500.0), testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);

        assertThatThrownBy(() -> conversionsService.findAccessibleById(conversion.getId(), principal(999L, false)))
                .isInstanceOf(jakarta.persistence.EntityNotFoundException.class);
    }

    @Test
    void findAdminAccessibleById_shouldRejectNonAdmin() {
        conversionsService.exchangeClient(buildBankForm(500.0), testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);

        assertThatThrownBy(() -> conversionsService.findAdminAccessibleById(conversion.getId(), principal(testEmployee.getId(), false)))
                .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
    }

    private kg.addtech.brokersclient.dto.security.EmployeePrincipalDto principal(Long id, boolean admin) {
        return kg.addtech.brokersclient.dto.security.EmployeePrincipalDto.builder()
                .id(id)
                .email("principal-" + id + "@example.com")
                .fullName("Principal " + id)
                .phone("000")
                .password("password")
                .enabled(true)
                .authorities(admin
                        ? List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))
                        : java.util.Collections.emptyList())
                .sidebars(java.util.Collections.emptyList())
                .build();
    }
```

Also add static import:

```java
import static org.assertj.core.api.Assertions.assertThatThrownBy;
```

- [ ] **Step 4: Run the focused failing service access tests**

Run:

```bash
mvn test -Dtest=ConversionsServiceIntegrationTest#findAccessibleById_shouldHideAnotherClientsConversion,ConversionsServiceIntegrationTest#findAdminAccessibleById_shouldRejectNonAdmin
```

Expected: compilation fails because `findAccessibleById` and `findAdminAccessibleById` do not exist.

- [ ] **Step 5: Add guarded lookup methods**

In `ConversionsService`, add imports:

```java
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
```

Add methods:

```java
    public Conversion findAccessibleById(Long id, EmployeePrincipalDto principal) {
        Conversion conversion = conversionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Conversion not found"));
        if (principal.hasRole("ROLE_ADMIN") || conversion.getCreatedBy().getId().equals(principal.getId())) {
            return conversion;
        }
        throw new EntityNotFoundException("Conversion not found");
    }

    public Conversion findAdminAccessibleById(Long id, EmployeePrincipalDto principal) {
        if (!principal.hasRole("ROLE_ADMIN")) {
            throw new AccessDeniedException("Admin role required");
        }
        return conversionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Conversion not found"));
    }
```

- [ ] **Step 6: Route controller ids through the service**

In `ConversionController`, change direct id handlers to this shape:

```java
    @GetMapping("/execute")
    public ModelAndView edit(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") Long id
    ) {
        Conversion conversion = service.findAdminAccessibleById(id, principal);
        return new ModelAndView(String.join("/", templates(), "edit"))
                .addObject("domain", new ConversionForm(conversion));
    }
```

```java
    @PostMapping("/execute")
    public ModelAndView edit(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") Long id,
            @ModelAttribute("domain") @Valid ConversionForm form,
            BindingResult bindingResult
    ) {
        Conversion conversion = service.findAdminAccessibleById(id, principal);
        if (bindingResult.hasErrors()) {
            return new ModelAndView(String.join("/", templates(), "edit"))
                    .addObject("domain", form);
        }
        service.execute(conversion, form);
        return RedirectUtil.redirect(String.join("/", url(), "executed"));
    }
```

```java
    @GetMapping("/view")
    public ModelAndView view(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") Long id
    ) {
        Conversion conversion = service.findAccessibleById(id, principal);
        return new ModelAndView(String.join("/", templates(), "view"))
                .addObject("domain", new ConversionForm(conversion));
    }
```

```java
    @GetMapping("/cancel")
    public ModelAndView cancel(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") Long id
    ) {
        Conversion conversion = service.findAdminAccessibleById(id, principal);
        service.cancel(conversion);
        return RedirectUtil.redirect(String.join("/", url(), "canceled"));
    }
```

- [ ] **Step 7: Add 403 handling**

In `ExceptionAdvice`, add import:

```java
import org.springframework.security.access.AccessDeniedException;
```

Add handler:

```java
    @ExceptionHandler(value = {AccessDeniedException.class})
    public void accessDenied(AccessDeniedException e, HttpServletResponse response) throws IOException {
        LOGGER.warn("Access denied: {}", e.getMessage());
        response.sendError(HttpStatus.FORBIDDEN.value(), e.getMessage());
    }
```

- [ ] **Step 8: Add server-side conversion validation**

In `ConversionFormValidator.validate`, after the existing balance validation block, add these checks:

```java
            if (currentSum == null || currentSum.signum() <= 0) {
                errors.rejectValue("currentSum", "incorrect-amount");
            }

            boolean marketRate = Boolean.TRUE.equals(form.getMarketRate());
            if (!marketRate) {
                BigDecimal exchangeRate = form.getExchangeRateAmount();
                if (exchangeRate == null || exchangeRate.signum() <= 0) {
                    errors.rejectValue("exchangeRate", "incorrect-amount");
                }
            }

            if (Boolean.TRUE.equals(form.getCurrentIsCrypto()) && Boolean.TRUE.equals(form.getTargetIsCrypto())) {
                errors.rejectValue("targetCurrency", "incorrect-currency");
            }

            if (!Boolean.TRUE.equals(form.getCurrentIsCrypto())
                    && !Boolean.TRUE.equals(form.getTargetIsCrypto())
                    && (form.getCommissionSource() == null
                    || (!form.getCommissionSource().equals("CURRENT") && !form.getCommissionSource().equals("TARGET")))) {
                errors.rejectValue("commissionSource", "incorrect-value");
            }
```

Then add a private helper in `ConversionFormValidator`:

```java
    private boolean hasReferenceType(kg.addtech.brokersclient.entity.reference.CommonReference reference, long typeId) {
        return reference != null
                && reference.getType() != null
                && reference.getType().getId() != null
                && reference.getType().getId().equals(typeId);
    }
```

Use it to reject mismatched currency flags:

```java
            if (form.getCurrentCurrency() != null) {
                boolean expectedCrypto = Boolean.TRUE.equals(form.getCurrentIsCrypto());
                boolean matches = expectedCrypto
                        ? hasReferenceType(form.getCurrentCurrency(), 4L)
                        : hasReferenceType(form.getCurrentCurrency(), 2L);
                if (!matches) {
                    errors.rejectValue("currentCurrency", "incorrect-currency");
                }
            }

            if (form.getTargetCurrency() != null) {
                boolean expectedCrypto = Boolean.TRUE.equals(form.getTargetIsCrypto());
                boolean matches = expectedCrypto
                        ? hasReferenceType(form.getTargetCurrency(), 4L)
                        : hasReferenceType(form.getTargetCurrency(), 2L);
                if (!matches) {
                    errors.rejectValue("targetCurrency", "incorrect-currency");
                }
            }
```

- [ ] **Step 9: Add translation messages for validation keys**

In `src/main/resources/translation/messages.properties`, add:

```properties
incorrect-currency=Некорректная валюта
incorrect-value=Некорректное значение
conversion.commissionSource=Комиссию удерживать из
```

- [ ] **Step 10: Run controller, service access, and validator-adjacent tests**

Run:

```bash
mvn test -Dtest=ConversionControllerTest,ConversionsServiceIntegrationTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 11: Commit Task 4**

Run:

```bash
git add src/main/java/kg/addtech/brokersclient/validator/ConversionFormValidator.java src/main/java/kg/addtech/brokersclient/service/ConversionsService.java src/main/java/kg/addtech/brokersclient/controller/web/ConversionController.java src/main/java/kg/addtech/brokersclient/advice/ExceptionAdvice.java src/main/resources/translation/messages.properties src/test/java/kg/addtech/brokersclient/controller/web/ConversionControllerTest.java src/test/java/kg/addtech/brokersclient/service/integration/ConversionsServiceIntegrationTest.java
git commit -m "Guard conversion routes and validate commission inputs"
```

---

### Task 5: Show Commission in History and Exports

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/form/requisites/HistoryForm.java`
- Modify: `src/main/resources/templates/expulsion/index.ftl`
- Modify: `src/main/java/kg/addtech/brokersclient/service/report/ExpulsionExcelReportWriter.java`
- Modify: `src/main/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriter.java`
- Test: `src/test/java/kg/addtech/brokersclient/form/requisites/HistoryFormTest.java`
- Test: `src/test/java/kg/addtech/brokersclient/service/report/ExpulsionExcelReportWriterTest.java`
- Test: `src/test/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriterTest.java`

- [ ] **Step 1: Write HistoryForm commission tests**

Append to `HistoryFormTest`:

```java
    @Test
    void conversionChargedSideShowsCommissionOnce() {
        History current = baseHistory(ActionType.CONVERSION);
        current.setConversionType(kg.addtech.brokersclient.enumerated.ConversionType.CURRENT);

        kg.addtech.brokersclient.entity.Conversion conversion = new kg.addtech.brokersclient.entity.Conversion();
        conversion.setCommissionSource(kg.addtech.brokersclient.enumerated.ConversionType.CURRENT);
        conversion.setCommissionSum(new BigDecimal("1.00"));
        conversion.setCommissionCurrency(current.getCurrency());
        current.setConversion(conversion);

        HistoryForm form = new HistoryForm(current);

        assertThat(form.getCommission()).isEqualTo("1.00 USDT");
    }

    @Test
    void conversionOppositeSideLeavesCommissionBlank() {
        History target = baseHistory(ActionType.CONVERSION);
        target.setConversionType(kg.addtech.brokersclient.enumerated.ConversionType.TARGET);

        kg.addtech.brokersclient.entity.Conversion conversion = new kg.addtech.brokersclient.entity.Conversion();
        conversion.setCommissionSource(kg.addtech.brokersclient.enumerated.ConversionType.CURRENT);
        conversion.setCommissionSum(new BigDecimal("1.00"));
        conversion.setCommissionCurrency(target.getCurrency());
        target.setConversion(conversion);

        HistoryForm form = new HistoryForm(target);

        assertThat(form.getCommission()).isEmpty();
    }
```

- [ ] **Step 2: Run the failing form test**

Run:

```bash
mvn test -Dtest=HistoryFormTest
```

Expected: compilation fails because `HistoryForm#getCommission()` does not exist.

- [ ] **Step 3: Add commission mapping**

In `HistoryForm`, add field:

```java
    String commission;
```

At the end of the constructor, add:

```java
        if (entity.getConversion() != null
                && entity.getConversionType() != null
                && entity.getConversion().getCommissionSource() != null
                && entity.getConversion().getCommissionSum() != null
                && entity.getConversion().getCommissionCurrency() != null
                && entity.getConversionType().equals(entity.getConversion().getCommissionSource())) {
            this.commission = MoneyValue.formatDisplay(entity.getConversion().getCommissionSum())
                    + " "
                    + entity.getConversion().getCommissionCurrency().getTitle();
        } else {
            this.commission = "";
        }
```

- [ ] **Step 4: Show commission in HTML history**

In `src/main/resources/templates/expulsion/index.ftl`, below the exchange-rate block, add:

```ftl
                                                    <#if a.commission?? && a.commission?has_content>
                                                        <div class="media-annotation"><strong>Комиссия:</strong> ${a.commission}</div>
                                                    </#if>
```

- [ ] **Step 5: Update Excel report header and row**

In `ExpulsionExcelReportWriter.REPORT_HEADERS`, replace the array with:

```java
    private static final String[] REPORT_HEADERS = {
            "Дата операции",
            "Тип операции",
            "Сумма",
            "Валюта",
            "Курс обмена",
            "Комиссия",
            "Адрес авторизованного кошелька клиента"
    };
```

Update header/title merges from last column `5` to `6`.

In `addHistoryTable`, write commission at column `5` and wallet address at column `6`:

```java
            setCell(row, 5, item != null ? item.getCommission() : "", styles.tableCellRight);
            setCell(row, 6, item != null ? item.getAuthorizedWalletAddress() : "", styles.tableCell);
```

Update the fixed wallet width line to:

```java
            sheet.setColumnWidth(6, Math.max(sheet.getColumnWidth(6), 13_000));
```

- [ ] **Step 6: Update PDF report header and row**

In `ExpulsionPdfReportWriter`, replace headers and widths:

```java
    private static final String[] REPORT_HEADERS = {
            "Дата операции",
            "Тип операции",
            "Сумма",
            "Валюта",
            "Курс обмена",
            "Комиссия",
            "Адрес авторизованного кошелька клиента"
    };
    private static final float[] REPORT_COLUMN_WIDTHS = {1.7f, 1.8f, 1.5f, 1.0f, 1.2f, 1.2f, 2.8f};
```

In `addHistoryTable`, insert the commission cell before wallet address:

```java
            table.addCell(cell(item != null ? item.getCommission() : "", bodyFont, null, Element.ALIGN_RIGHT));
```

- [ ] **Step 7: Update report tests**

In `ExpulsionExcelReportWriterTest.writesBrandedExcelReportWithHistoryAndBalances`, set:

```java
        row.setCommission("1.00 USDT");
```

Change assertions:

```java
            assertThat(sheet.getRow(9).getCell(5).getStringCellValue()).isEqualTo("Комиссия");
            assertThat(sheet.getRow(9).getCell(6).getStringCellValue())
                    .isEqualTo("Адрес авторизованного кошелька клиента");
            assertThat(sheet.getRow(10).getCell(5).getStringCellValue()).isEqualTo("1.00 USDT");
            assertThat(sheet.getRow(10).getCell(6).getStringCellValue())
                    .isEqualTo("TX7AUeuMjbVwJK7fC3db72vmuPJ3SR3tBA");
```

In `ExpulsionPdfReportWriterTest.writesNonEmptyBrandedPdfReport`, set:

```java
        row.setCommission("1.00 USDT");
```

Replace the `contains(...)` assertion with:

```java
        assertThat(text).contains(
                "ZAFIRAN",
                "ОсОО \"Мартэн Файнэнс\"",
                "72025PPVA000",
                "-452,745.13",
                "1.00 USDT",
                "Сальдо на конец периода",
                "Валюта: СОМ 12,345",
                "ВА: USDT 67.89"
        );
```

- [ ] **Step 8: Run report and form tests**

Run:

```bash
mvn test -Dtest=HistoryFormTest,ExpulsionExcelReportWriterTest,ExpulsionPdfReportWriterTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 9: Commit Task 5**

Run:

```bash
git add src/main/java/kg/addtech/brokersclient/form/requisites/HistoryForm.java src/main/resources/templates/expulsion/index.ftl src/main/java/kg/addtech/brokersclient/service/report/ExpulsionExcelReportWriter.java src/main/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriter.java src/test/java/kg/addtech/brokersclient/form/requisites/HistoryFormTest.java src/test/java/kg/addtech/brokersclient/service/report/ExpulsionExcelReportWriterTest.java src/test/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriterTest.java
git commit -m "Show conversion commission in statements"
```

---

### Task 6: Add Fiat-to-Fiat Commission Source UI

**Files:**
- Modify: `src/main/resources/templates/conversion/conversion.ftl`
- Modify: `src/main/resources/templates/conversion/conversionClient.ftl`
- Modify: `src/main/resources/templates/conversion/edit.ftl`
- Modify: `src/main/resources/templates/conversion/view.ftl`
- Modify: `src/main/resources/translation/messages.properties`
- Test: `src/test/java/kg/addtech/brokersclient/controller/web/ConversionControllerTest.java`

- [ ] **Step 1: Add translation text**

In `messages.properties`, add:

```properties
conversion.commissionSource.current=Исходной суммы
conversion.commissionSource.target=Полученной суммы
```

- [ ] **Step 2: Add the selector markup to editable forms**

In each editable conversion template (`conversion.ftl`, `conversionClient.ftl`, `edit.ftl`), add this block below `targetCurrency` and above `resultSum`:

```ftl
                        <div class="form-group" id="commission-source-group">
                            <label class="control-label col-sm-4">Комиссию удерживать из:</label>
                            <div class="col-sm-8">
                                <label class="radio-inline">
                                    <input type="radio" name="commissionSource" value="CURRENT" class="styled"
                                           <#if domain.commissionSource?? && domain.commissionSource == "CURRENT">checked</#if>>
                                    <@spring.message "conversion.commissionSource.current"/>
                                </label>
                                <label class="radio-inline">
                                    <input type="radio" name="commissionSource" value="TARGET" class="styled"
                                           <#if !(domain.commissionSource??) || domain.commissionSource == "TARGET">checked</#if>>
                                    <@spring.message "conversion.commissionSource.target"/>
                                </label>
                            </div>
                            <@spring.bind "domain.commissionSource"/>
                            <@spring.showErrors "<br>" "text-danger" />
                        </div>
```

- [ ] **Step 3: Add selector visibility and fixed-direction normalization in JavaScript**

In each editable conversion template, add this function near the existing `calculateResult()`:

```javascript
        function updateCommissionSourceVisibility() {
            const currentIsCrypto = $("#currentIsCrypto").is(":checked");
            const targetIsCrypto = $("#targetIsCrypto").is(":checked");
            const group = $("#commission-source-group");

            if (!currentIsCrypto && !targetIsCrypto) {
                group.show();
                if (!$("input[name='commissionSource']:checked").length) {
                    $("input[name='commissionSource'][value='TARGET']").prop("checked", true);
                }
                return;
            }

            group.hide();
            if (!currentIsCrypto && targetIsCrypto) {
                $("input[name='commissionSource'][value='CURRENT']").prop("checked", true);
            } else if (currentIsCrypto && !targetIsCrypto) {
                $("input[name='commissionSource'][value='TARGET']").prop("checked", true);
            }
        }
```

Call it in every `currentIsCrypto`, `targetIsCrypto`, and `document.ready` path:

```javascript
            updateCommissionSourceVisibility();
            calculateResult();
```

Also bind:

```javascript
        $("input[name='commissionSource']").change(calculateResult);
```

- [ ] **Step 4: Adjust preview calculation**

Update each editable template's `calculateResult()` to subtract `0%` using the same direction rules as backend:

```javascript
            let result;
            const feeRate = 0;
            const currentIsCrypto = $("#currentIsCrypto").is(":checked");
            const targetIsCrypto = $("#targetIsCrypto").is(":checked");
            const commissionSource = $("input[name='commissionSource']:checked").val();

            if (!currentIsCrypto && targetIsCrypto) {
                const netSource = currentSum - (currentSum * feeRate);
                result = $("#reverseExchangeRate").is(":checked")
                        ? netSource / exchangeRate
                        : netSource * exchangeRate;
            } else if (currentIsCrypto && !targetIsCrypto) {
                const gross = $("#reverseExchangeRate").is(":checked")
                        ? currentSum / exchangeRate
                        : currentSum * exchangeRate;
                result = gross - (gross * feeRate);
            } else if (!currentIsCrypto && !targetIsCrypto && commissionSource === "CURRENT") {
                const netSource = currentSum - (currentSum * feeRate);
                result = $("#reverseExchangeRate").is(":checked")
                        ? netSource / exchangeRate
                        : netSource * exchangeRate;
            } else {
                const gross = $("#reverseExchangeRate").is(":checked")
                        ? currentSum / exchangeRate
                        : currentSum * exchangeRate;
                result = gross - (gross * feeRate);
            }
```

Keep existing formatting functions and submit normalization.

- [ ] **Step 5: Add read-only selector display**

In `view.ftl`, add the same selector block, then keep the existing read-only script that disables all inputs. This shows the persisted side without allowing edits.

- [ ] **Step 6: Run controller smoke tests**

Run:

```bash
mvn test -Dtest=ConversionControllerTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 7: Commit Task 6**

Run:

```bash
git add src/main/resources/templates/conversion/conversion.ftl src/main/resources/templates/conversion/conversionClient.ftl src/main/resources/templates/conversion/edit.ftl src/main/resources/templates/conversion/view.ftl src/main/resources/translation/messages.properties src/test/java/kg/addtech/brokersclient/controller/web/ConversionControllerTest.java
git commit -m "Add commission source selector to conversion forms"
```

---

### Task 7: Update Documentation and Run Full Verification

**Files:**
- Modify: `docs/domain-model.md`
- Modify: `docs/api.md`
- Modify: tests touched in previous tasks if final verification exposes gaps.

- [ ] **Step 1: Update domain model documentation**

In `docs/domain-model.md`, under `Conversion`, add rows:

```markdown
| commissionSum | BigDecimal | Сумма комиссии за конвертацию |
| commissionCurrency | CommonReference | Валюта, в которой удержана комиссия |
| commissionSource | ConversionType | Сторона удержания комиссии: CURRENT или TARGET |
```

Add a paragraph after the history note:

```markdown
Комиссия по конвертации рассчитывается автоматически по ставке 0%. Для fiat→crypto комиссия удерживается из исходного фиата до обмена. Для crypto→fiat комиссия удерживается из полученного фиата после обмена. Для fiat→fiat пользователь выбирает сторону удержания: CURRENT или TARGET. История списывает полную исходную сумму и зачисляет целевую сумму уже за минусом комиссии.
```

- [ ] **Step 2: Update API documentation**

In `docs/api.md`, in the money field list, add:

```markdown
- `commissionSource`
```

In the conversion section, add:

```markdown
Backend пересчитывает `resultSum`, `commissionSum`, `commissionCurrency` и `commissionSource` при создании или исполнении конверсии. Отправленное браузером `resultSum` используется только как предварительный UI-расчёт и не является источником истины.

Комиссия фиксирована: 0%.

- fiat→crypto: комиссия удерживается из исходной фиатной суммы до обмена.
- crypto→fiat: комиссия удерживается из полученной фиатной суммы после обмена.
- fiat→fiat: форма отправляет `commissionSource = CURRENT` или `TARGET`.
- crypto→crypto: не поддерживается.
```

- [ ] **Step 3: Run focused verification suite**

Run:

```bash
mvn test -Dtest=ConversionCommissionCalculatorTest,ConversionsServiceIntegrationTest,HistoryServiceIntegrationTest,HistoryFormTest,ConversionControllerTest,ExpulsionExcelReportWriterTest,ExpulsionPdfReportWriterTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 4: Run full test suite**

Run:

```bash
mvn test
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 5: Inspect git diff**

Run:

```bash
git status --short
git diff --check
```

Expected:

```text
git diff --check
```

prints no output. `git status --short` shows only files intentionally changed by this plan.

- [ ] **Step 6: Commit Task 7**

Run:

```bash
git add docs/domain-model.md docs/api.md
git commit -m "Document conversion commission behavior"
```

---

## Final Verification Before PR

- [ ] Run:

```bash
mvn test
```

Expected: `BUILD SUCCESS`.

- [ ] Run:

```bash
git log --oneline -8
git status --short
```

Expected: recent commits correspond to the task commits above; working tree is clean.

- [ ] PR description must include:

```markdown
## Documentation

Updated `docs/domain-model.md` and `docs/api.md` to describe conversion commission fields, calculation rules, and statement output.
```
