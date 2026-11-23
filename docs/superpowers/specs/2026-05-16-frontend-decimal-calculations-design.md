# Frontend decimal calculations — design

## Context

The backend already stores and calculates monetary values with
`BigDecimal`. The browser contract in `docs/api.md` also says that money is
submitted as text, not as JavaScript numbers. Some frontend screens still
parse money through `Number`, `MoneyFormat.parseDecimal`, `Math.abs`, and
`toFixed`, which can reintroduce binary floating point differences in live
previews.

## Goal

Move all frontend monetary calculations to decimal string arithmetic so
browser previews match backend `BigDecimal` behavior as closely as possible.
Formatting and form submission continue to use plain decimal strings.

## Approach

Add a shared `assets/js/core/money-decimal.js` utility. It will parse decimal
strings into a `BigInt` coefficient plus scale, then provide the operations
needed by the current UI:

- `add`, `subtract`, `multiply`, `divide`;
- `abs`, `isPositive`, `isZero`;
- `round(scale)` using Java `RoundingMode.HALF_UP` semantics;
- `toPlainString(scale, minScale)` and display formatting helpers.

This avoids a new frontend build pipeline and avoids vendoring a third-party
library into the legacy static asset setup. `BigInt` is already used by the
current conversion templates, so this follows the existing browser baseline.

## Scope

Update these frontend calculation paths:

- conversion creation, edit, client, and view templates;
- bank output commission recalculation;
- crypto output commission recalculation;
- shared documentation for frontend money arithmetic.

`MoneyFormat` remains responsible for normalizing user input and display
formatting. It must no longer be used as a calculation parser in monetary
formulas.

## Rounding Rules

The frontend mirrors the backend conversion calculator:

- fiat amounts and fiat commission: scale `2`;
- crypto amounts: scale `8`;
- exchange-rate division intermediate: scale `16`;
- commission rate: `0`;
- final derived values are rounded once with half-up rounding.

Output commission screens keep their existing final scales: bank output uses
`2`, crypto output uses `8`.

## Testing

Add a Node-based test script for the static JS utility. The test covers:

- half-up rounding including boundary values;
- conversion scenarios already covered by backend tests;
- percent-to-commission and commission totals for output forms;
- no precision loss for values that would fail under binary floats.

Run the JS test directly with `node`, and keep the existing Maven tests as the
backend verification path.
