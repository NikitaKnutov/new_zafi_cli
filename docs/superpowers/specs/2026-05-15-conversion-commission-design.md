# Conversion commission design

**Date:** 2026-05-15

## Problem

Conversion operations do not currently calculate a broker commission. The current conversion model stores the source amount, exchange rate, and result amount, while withdrawal commissions are handled separately through `Output` and `Commission`.

The required behavior is to calculate a `0%` commission during conversion, subtract it from fiat according to the conversion direction, expose the commission as a separate field in the operation statement, and ensure statement amounts reflect the amount after commission where applicable.

## Scope

This design covers conversion commission calculation for:

- fiat to crypto;
- crypto to fiat;
- fiat to fiat.

Crypto to crypto conversion is out of scope because that conversion type is not supported by the business flow.

## Current Context

The application is a Spring MVC application with:

- `Conversion` storing `sum`, `exchangeRate`, `resultSum`, source and target currencies, requisites, and crypto flags.
- `ConversionsService` creating and executing conversions.
- `HistoryService` creating two `History` rows for each conversion: `CURRENT` for source-side balance movement and `TARGET` for target-side balance movement.
- `HistoryForm`, `ExpulsionExcelReportWriter`, and `ExpulsionPdfReportWriter` producing HTML, Excel, and PDF statement views.
- `Commission` currently tied to `Output`, not `Conversion`.

The existing forms compute `resultSum` in JavaScript, but the backend mostly trusts the submitted form values.

## Considered Approaches

### Recommended: Store Commission Fields on Conversion

Add explicit commission fields to `Conversion`:

- commission amount;
- commission currency;
- commission source.

This keeps conversion-specific commission data close to the conversion calculation and lets statement rendering read it through the existing `History -> Conversion` relationship.

Trade-off: conversion commission will not reuse the existing `Commission` entity, but that entity is currently output-specific and extending it would add unnecessary coupling.

### Alternative: Extend Commission for Conversion

Allow `Commission` to point to either `Output` or `Conversion`.

This creates a single commission table, but it requires broader schema and service changes. It also makes the existing output commission model more complex for little immediate benefit.

### Alternative: Calculate on the Fly

Do not store commission values and derive them whenever statements are rendered.

This avoids a database migration but is unsafe for audit and historical statements. If the formula or rounding changes later, old operations may render differently.

## Accepted Design

### Domain Model

Add conversion commission data to `Conversion`:

- `commissionSum`: calculated commission amount.
- `commissionCurrency`: currency in which the commission was charged.
- `commissionSource`: whether the commission was deducted from the source amount or from the target amount.

The commission rate is fixed at `0%`.

`commissionSource` reuses the existing `ConversionType` enum
(`kg.addtech.brokersclient.enumerated.ConversionType`, values `CURRENT`,
`TARGET`) rather than introducing a new enum, to stay aligned with the
existing conversion history terminology:

- `CURRENT`: commission deducted from the source side;
- `TARGET`: commission deducted from the target side.

Java / persistence shape:

- `Conversion.commissionSum`: `BigDecimal`, `@Column(precision = 19, scale = 8)`,
  nullable (legacy rows stay `NULL`). Same `@Audited` pattern as existing
  `Conversion` money fields; the currency relationship uses
  `targetAuditMode = NOT_AUDITED` like other `Conversion` references.
- `Conversion.commissionCurrency`: `@ManyToOne` to the common reference
  currency entity, nullable, FK `commission_currency_id`.
- `Conversion.commissionSource`: `ConversionType`, `@Enumerated(EnumType.STRING)`,
  stored as `varchar(50)`, nullable for legacy rows.
- Form binding: `ConversionForm` gains a `String commissionSource` field
  (raw submitted value). The service parses it to `ConversionType`; an
  unparseable or absent value is treated as "not supplied" and then
  normalized per the direction rules below (it is never persisted raw).
  `commissionSum` and `commissionCurrency` are **not** form fields — they are
  always backend-derived.
- DB-level integrity: `commission_source` is constrained to the set
  `{CURRENT, TARGET, NULL}` via a `CHECK` constraint in the migration so a
  tampered direct write cannot store an invalid value.

### Calculation Variables

All formulas use these named variables. They map to existing persisted columns
so there is no ambiguity about source vs. target:

- `sourceAmount` = `Conversion.sum` (form field `currentSum`), always in the
  `currentCurrency` (source side).
- `grossTargetAmount` = the exchanged amount in `targetCurrency` before any fee.
- `fee` = the commission amount, charged in `commissionCurrency`.
- `netTargetAmount` = `Conversion.resultSum` (form field `resultSum`), the
  amount actually credited to the target side, persisted net of commission
  where applicable.
- `rate` = `Conversion.exchangeRate`.

`reverseExchangeRate` only flips multiplication vs. division; it never changes
which side is source or target.

### Calculation Rules

For fiat to crypto (`currentIsCrypto = false`, `targetIsCrypto = true`):

- `fee = sourceAmount * 0` (in `currentCurrency`).
- Net source after fee: `netSource = sourceAmount - fee`.
- If `reverseExchangeRate = true`: `netTargetAmount = netSource / rate`.
- If `reverseExchangeRate = false`: `netTargetAmount = netSource * rate`.
- `commissionCurrency` = source fiat currency (`currentCurrency`).
- `commissionSource` is fixed to `CURRENT`.

Worked example: `sourceAmount = 1000 KGS`, `rate` such that
`reverseExchangeRate = false`. `fee = 1.0 KGS`, `netSource = 999 KGS`,
`netTargetAmount = 999 * rate` crypto. `CURRENT` history debits `1000 KGS`;
`TARGET` history credits the crypto computed from `999 KGS`.

For crypto to fiat (`currentIsCrypto = true`, `targetIsCrypto = false`):

- If `reverseExchangeRate = true`: `grossTargetAmount = sourceAmount / rate`.
- If `reverseExchangeRate = false`: `grossTargetAmount = sourceAmount * rate`.
- `fee = grossTargetAmount * 0` (in `targetCurrency`).
- `netTargetAmount = grossTargetAmount - fee`.
- `commissionCurrency` = target fiat currency (`targetCurrency`).
- `commissionSource` is fixed to `TARGET`.

For fiat to fiat:

- The user chooses where to deduct commission:
  - from the source amount before exchange;
  - from the target amount after exchange.
- The UI should show an explicit selector such as `Комиссию удерживать из: исходной суммы / полученной суммы`.
- The commission currency matches the chosen side.
- When `commissionSource = CURRENT`: `fee = sourceAmount * 0` in
  `currentCurrency`; exchange `sourceAmount - fee` to produce
  `netTargetAmount`; `commissionCurrency = currentCurrency`.
- When `commissionSource = TARGET`: exchange the full `sourceAmount` to
  `grossTargetAmount`; `fee = grossTargetAmount * 0` in `targetCurrency`;
  `netTargetAmount = grossTargetAmount - fee`;
  `commissionCurrency = targetCurrency`.

Crypto to crypto is not supported and does not need fee behavior.

### Backend as Source of Truth

The backend must calculate and persist:

- `commissionSum`;
- `commissionCurrency`;
- `commissionSource`;
- `resultSum`.

JavaScript may continue to calculate a preview for usability, but submitted `resultSum` must not be trusted. On create and execute flows, the backend recalculates the result from `currentSum`, `exchangeRate`, crypto flags, and commission source.

If the form submits a commission source that is invalid for the direction, backend logic ignores or normalizes it:

- fiat to crypto always uses source/current;
- crypto to fiat always uses target/result;
- fiat to fiat uses the submitted choice;
- crypto to crypto is invalid or unsupported.

Available-balance validation continues to check the full source amount, because that full source amount is blocked or debited from the source balance.

#### Market-rate request lifecycle

`exchangeClient` creates a conversion with status `NEW` and, when
`marketRate = true`, may have a `NULL` `exchangeRate` and `NULL`/zero
`resultSum` at request time (this is the existing behavior). Commission
follows the rate:

- At request time (`NEW`, no rate yet): `commissionSum` and
  `commissionCurrency` are left `NULL`. The `TARGET` history row is created
  `PENDING` with amount `0` exactly as today (no commission shown).
  `commissionSource` is still recorded if it is determinate from the
  direction (fiat→crypto ⇒ `CURRENT`, crypto→fiat ⇒ `TARGET`); for
  fiat→fiat the submitted choice is stored at request time.
- At execution time (`execute`, rate now known): the backend computes
  `commissionSum`, `commissionCurrency`, and the net `resultSum` from the
  resolved `exchangeRate`, then updates the `CURRENT`/`TARGET` history rows
  to `EXECUTED` with the final amounts (full source debit, net target
  credit), reusing the existing `exchangeClientExecute` flow.
- A direct admin `exchange` (status `EXECUTED` immediately) always has a
  rate, so commission is computed inline at create time.

If a market-rate conversion is executed and the rate is still missing, the
implementation must reject execution before persistence; no commission is
computed.

### History and Statement Amounts

For conversion history:

- The `CURRENT` history row remains a negative movement for the full source amount.
- The `TARGET` history row stores the target credited amount after commission.
- This keeps balances correct and makes the statement target amount match the amount received after fee.

For statement display:

- `HistoryForm` gains a `String commission` field (formatted
  `<amount> <currency>` or empty), populated only on the **single charged-side
  row**: the conversion history row whose `conversionType` equals the
  conversion's `commissionSource`. The opposite conversion row and all
  non-conversion rows leave it empty. This guarantees the fee is reported
  exactly once per conversion and never appears to be charged twice.
- Non-conversion history rows leave the commission field empty.
- When building `HistoryForm`, eagerly fetch `conversion.commissionCurrency`
  (join fetch or explicit access within the transaction) to avoid
  lazy-initialization errors during report rendering.
- HTML expulsion history shows `Комиссия: <amount> <currency>` when available.
- Excel and PDF statement exports add a `Комиссия` column. Column order
  becomes: `Дата операции, Тип операции, Сумма, Валюта, Курс обмена,
  Комиссия, Адрес авторизованного кошелька` — the new column is inserted
  before the wallet-address column so the wide address column stays last.
- Excel: the new `Комиссия` column is auto-sized like the other amount
  columns; the wallet-address column keeps its fixed ~13000-twip width.
- PDF: `REPORT_COLUMN_WIDTHS` grows from 6 to 7 entries. Use
  `{1.7f, 1.8f, 1.5f, 1.0f, 1.2f, 1.2f, 2.8f}` (the new `1.2f` mirrors the
  exchange-rate column) so total width and the unicode font setup are
  unchanged otherwise.
- Empty commission renders as an empty cell (not `0`) in Excel/PDF and is
  omitted entirely (no `Комиссия:` label) in HTML for legacy/non-conversion
  rows.

The statement sum column must remain the history row amount. For the target conversion row, that amount is already net of commission.

### Conversion Forms

Update conversion forms:

- `/conversion`;
- `/conversion/client`;
- `/conversion/execute`.

For fiat to fiat, show the commission-source selector.

For fiat to crypto and crypto to fiat, hide or disable the selector because the rule is fixed. The backend still enforces the fixed rule.

The UI preview should display the recalculated result and commission where practical, but the backend result is authoritative.

### Conversion Tables

Adding a commission column to the conversion request table is optional. The minimum required behavior is to show the commission in conversion details and operation statements.

### Rounding and Precision

Follow the project money conventions established in
`docs/superpowers/specs/2026-04-28-bigdecimal-money-design.md`:

- `BigDecimal` for all stored monetary values.
- `numeric(19, 8)` for new money columns.
- explicit `RoundingMode.HALF_UP` for every percentage and division step.

Rounding table — scale is applied **once, at the end** of each derived value,
not on intermediate sub-expressions (intermediates keep full precision):

| Value | Category | Final scale | When rounded |
|-------|----------|-------------|--------------|
| `fee` / `commissionSum` | fiat currency | 2 | after `amount * 0` |
| `fee` / `commissionSum` | crypto currency | 8 | after `amount * 0` |
| `grossTargetAmount` (intermediate) | — | full precision | not rounded |
| `netTargetAmount` / `resultSum` | fiat target | 2 | after subtract/exchange |
| `netTargetAmount` / `resultSum` | crypto target | 8 | after subtract/exchange |
| `netSource` (fiat→crypto, intermediate) | — | full precision | not rounded |

Rounding order: compute `fee` at full precision, round it to its currency
scale, **persist that rounded `fee` as `commissionSum`**, and derive
`netSource` / `netTargetAmount` from the rounded persisted `fee` (not the raw
unrounded fee) so the displayed commission and the net amount always
reconcile.

"fiat currency" means the side whose `*IsCrypto` flag is `false`; "crypto"
means the side whose flag is `true`. Commission for the supported directions is
always charged on a fiat side, so `commissionSum` is effectively scale 2; the
crypto row above is retained only to make the rule total.

The implementation must centralize this formula in one backend component
(e.g. a `ConversionCommissionCalculator`) consumed by both the create and
execute flows. JavaScript may duplicate it for preview only; the backend
component is authoritative.

## Security and Permissions

The commission work must not relax existing access rules. The following are
required and must be covered by tests:

- `/conversion` (admin instant `exchange`) and `/conversion/execute`
  (GET + POST) and `/conversion/cancel`: admin-only. A non-admin actor must
  not execute, cancel, or load the execute form for any conversion.
- `/conversion/client` (`exchangeClient`): the conversion is created for the
  acting client; a client may only create requests for itself.
- Listing: continue to filter by `createdBy` for non-admins (existing
  `ConversionsService.findAll` rule, ~line 146).
- Direct id routes — `/conversion/view`, GET/POST `/conversion/execute`,
  `/conversion/cancel` — currently bind `Conversion` straight from the id
  request param with no ownership check. The `findAll` list filter does
  **not** cover these. The implementation must add a guarded lookup (e.g.
  `ConversionsService.findAccessibleById(id, principal)` that throws/404s
  when a non-admin requests a conversion they do not own) and route all
  direct-id controller handlers through it, so a client cannot view,
  execute, or cancel another client's conversion or read its commission by
  guessing an id. Direct-URL tampering tests are required.
- Controllers bind `Conversion`/`ConversionForm` directly from request
  params; the backend must re-derive `commissionSum`, `commissionCurrency`,
  and `resultSum` and never trust submitted commission/result values
  regardless of role.

## Error Handling

Backend (server-side) validation matrix — each row is **enforced** before
persistence (the Result column states whether it rejects, normalizes, or
ignores) and is asserted by a test:

| Condition | Applies to | Result |
|-----------|-----------|--------|
| `sourceAmount` ≤ 0 | all directions | reject |
| manual `exchangeRate` ≤ 0 (non-market) | all directions | reject |
| `currentIsCrypto = true` AND `targetIsCrypto = true` | crypto→crypto | reject (unsupported) |
| fiat→fiat with absent/invalid `commissionSource` | fiat→fiat | reject |
| `commissionSource` mismatched with direction | fiat→crypto, crypto→fiat | normalize to the fixed value (do not reject) |
| currency `*IsCrypto` flag does not match the referenced currency's actual nature (fiat = `CommonReference.type.id = 2`, crypto/virtual asset = `type.id = 4`) | all directions | reject |
| both bank and crypto requisites supplied, or neither, for a side | admin instant `exchange` and `execute` only | reject (exactly one per side) |
| requisites do not belong to the acting account | admin instant `exchange` and `execute` only | reject |
| submitted `resultSum` / `commissionSum` differ from backend recompute | all directions | ignored (backend value wins), not an error |

Client `NEW` requests (`exchangeClient`) submit only currency/amount/rate
fields, plus `commissionSource` when the direction is fiat→fiat; they do not
bind source/target requisites (`exchangeClient` persists none).
Broker requisites are assigned during admin `execute`. Therefore the
exactly-one-requisite and requisite-ownership rules apply only to the admin
instant `exchange` and `execute` flows, not to client request creation.

Available-balance validation continues to check the **full** source amount.

If market-rate conversions leave `exchangeRate` or `resultSum` empty at
request time, the lifecycle in *Market-rate request lifecycle* applies:
commission is deferred to execution, and execution-time backend validation
must reject the operation if the rate is still missing.

## Database Migration

Add a Flyway migration for new conversion columns and their audit-table counterparts:

- `conversion.commission_sum numeric(19, 8)`;
- `conversion.commission_currency_id bigint references ref_common_reference(id)`;
- `conversion.commission_source varchar(50)`;
- matching columns in `conversion_aud`;
- a `CHECK` constraint on `conversion.commission_source` restricting it to
  `{'CURRENT', 'TARGET'}` (or `NULL` for legacy rows), matching the
  `ConversionType` enum.

Existing conversion rows can have `NULL` commission fields. Statement rendering treats missing commission values as empty to preserve historical data.

## Documentation Updates

The implementation PR must update relevant documentation:

- `docs/domain-model.md`: document new `Conversion` commission fields.
- `docs/api.md`: document backend-calculated conversion commission and the fiat-to-fiat selector behavior.

If implementation finds no further documentation changes are needed, the PR description must explicitly say why.

## Testing

Add or update tests for:

- fiat to crypto: commission deducted from source fiat before conversion;
- crypto to fiat: commission deducted from target fiat after conversion;
- fiat to fiat with source-side commission;
- fiat to fiat with target-side commission;
- backend recalculates `resultSum` instead of trusting submitted form value;
- `History` rows store full source debit and net target credit;
- `HistoryForm` exposes conversion commission;
- Excel and PDF statement headers and rows include the `Комиссия` column.

## Acceptance Criteria

- Conversion create and execute flows automatically calculate a `0%` commission.
- Withdrawal/output commission behavior is unchanged.
- Fiat to crypto and crypto to fiat use fixed commission-side rules.
- Fiat to fiat lets the user choose whether commission is deducted from source or target amount.
- Conversion result amounts saved in the database are net of commission where applicable.
- Operation statements expose the commission as a separate field.
- Target-side statement amounts for conversions are shown after commission.
- Existing historical conversions without commission data still render without errors.
- Relevant documentation is updated in the implementation PR.
