# BigDecimal money migration — design

**Date:** 2026-04-28
**Issue refs:** [#13](https://github.com/NikitaKnutov/zafiran_client/issues/13) (scientific notation), [#15](https://github.com/NikitaKnutov/zafiran_client/issues/15) (rounding to 2 decimals)

## Problem

Денежные поля по всему проекту хранятся и оперируют как `Double` / `DOUBLE PRECISION`:

- Java: `Double sum`, `exchangeRate`, `commissionSum`, `brokerageCommission`, `totalSum`, и т.д. в формах и сущностях.
- БД (PostgreSQL): `DOUBLE PRECISION` в `input`, `output`, `conversion`, `commission`, `bank_account`, `crypto_requisites_account`, `details_account`, `history`, и их `_aud` копиях.

Это:

1. Допускает дрейф точности при сложении/умножении (классическая `0.1 + 0.2 ≠ 0.3` проблема для денег).
2. При рендеринге через `Double.toString()` для больших значений выдаёт научную нотацию (`1.0E7`) — корень [#13](https://github.com/NikitaKnutov/zafiran_client/issues/13).
3. Не даёт серверного контроля над количеством знаков после запятой ([#15](https://github.com/NikitaKnutov/zafiran_client/issues/15)).

## Цель

Заменить `Double` на `java.math.BigDecimal` для всех денежных и курсовых полей; сменить колонки в Postgres на `numeric(p, s)`; обновить сервисы на `BigDecimal`-арифметику с явными `setScale(scale, HALF_UP)`.

## Не-цели

- Не трогаем `Double percent` (доля, не деньги) → можно оставить, либо мигрировать вторым этапом.
- Не меняем UI-инпуты с `type="number"` на `type="text"`+маска (это отдельный шаг, см. issue [#13](https://github.com/NikitaKnutov/zafiran_client/issues/13) follow-up).
- Не вводим макрос `formatNumber` для отображения (отдельный PR).

## Решение

### Java

Сменить `Double → BigDecimal` для следующих полей:

**Forms** (10 файлов):
- `InputForm.sum`
- `OutputForm.sum, brokerageCommission, otherCommission, totalSum, totalCommission`
- `CryptoInputForm.sum`
- `CryptoOutputForm.sum, brokerageCommission, otherCommission, totalSum, totalCommission`
- `ConversionForm.currentSum, exchangeRate, resultSum`
- `DistillationForm.currentSum, targetSum`
- `CommissionForm.commissionSum` (percent — оставляем `Double` пока)
- `BankAccountForm.sum, availableSum, blockedSum`
- `AdminBankAccountForm.sum`
- `DetailsAccountForm.sum`

**Entities** (5 файлов):
- `Input.sum`
- `Output.sum, brokerageCommission, otherCommission, totalSum, totalCommission`
- `Conversion.sum, exchangeRate, resultSum`
- `Commission.commissionSum`
- `History.sum`

**Mappers / DTO / Projections:** обновить сигнатуры (`BrokerCommissionView`, ассемблеры — там уже частично `BigDecimal`, надо унифицировать).

**Services:** все арифметические места (47+ getter-сайтов) переписать с `+ - * /` на `BigDecimal.add/subtract/multiply/divide`. Везде явный `.setScale(2, HALF_UP)` для фиатных сумм; для крипты и курсов — `setScale(8, HALF_UP)`.

### Точность и масштаб

| Категория | precision | scale | Применимо |
|---|---|---|---|
| Фиатные суммы | 19 | 2 | `Input.sum`, `Output.sum`, `History.sum`, `BankAccount.sum/available/blocked` |
| Курсы и крипто-суммы | 19 | 8 | `Conversion.exchangeRate`, `resultSum`, `currentSum`, `CryptoInput.sum`, etc. |
| Комиссии | 19 | 8 | `Commission.commissionSum` (могут быть и в фиате, и в ВА) |

Используем единый универсальный тип `numeric(19, 8)` во избежание per-column решений на первом этапе. 8 знаков после запятой достаточно для крипты (BTC=8, ETH=18 — у нас в основном BTC/USDT/etc.); фиат с 8 знаками просто хранится с нулями. Округление до 2 для отображения и до 2 для фиатных операций — в сервисах через `setScale(2, HALF_UP)`.

### БД (Postgres)

Миграция Flyway `V1.1745000000__money_to_numeric.sql`:

```sql
-- Таблица за таблицей: ALTER COLUMN ... TYPE numeric(19, 8) USING <col>::numeric;
ALTER TABLE input ALTER COLUMN sum TYPE numeric(19, 8) USING sum::numeric;
ALTER TABLE input_aud ALTER COLUMN sum TYPE numeric(19, 8) USING sum::numeric;
-- ...для всех затронутых таблиц и их _aud копий
```

`USING <col>::numeric` гарантирует прозрачную конвертацию без потери данных. Откат: `ALTER COLUMN ... TYPE double precision USING <col>::double precision;` (включить в `undo`/в комментарии скрипта).

`ddl-auto=validate` потребует, чтобы схема ↔ JPA-аннотации совпали. Hibernate маппит `BigDecimal` на `numeric` по умолчанию. Дополнительно проставляем `@Column(precision = 19, scale = 8)` в Java для строгости.

### FreeMarker / шаблоны

Минимальные правки: `BigDecimal.toString()` для значений, входящих в `2^21` → не научная нотация, не нужно ничего форматировать на стороне шаблона. Но `1E+22` BigDecimal всё-таки даст с экспонентой — поэтому в шаблонах использовать `?string["#0.##"]` или `toPlainString()`. Это покрывается отдельным PR (восстановление `formatNumber`-макроса), не входит в эту спеку.

## Этапность

PR разделён на стейджи, чтобы не делать гигантский diff:

| Stage | Содержание | Размер |
|---|---|---|
| **S1** | Flyway-миграция БД на `numeric(19,8)` для затронутых колонок (форвард-онли) | ~50 строк SQL |
| **S2** | Entities: `Double → BigDecimal` + `@Column(precision, scale)` в 5 сущностях, обновить сервисы под BigDecimal API | средний |
| **S3** | Forms: `Double → BigDecimal` в 10 формах + контроллеры/маппинг | средний |
| **S4** | Mappers / projections / assemblers — унификация типов | малый |

Каждый стейдж — отдельный PR со своим набором тестов. Между стейджами система должна билдиться (Hibernate `validate` → схема и сущности консистентны) и запускаться. **S1 и S2 не могут быть в разных PR** — иначе валидация ляжет: либо S1+S2 в одном PR, либо на S1 временно поставить `ddl-auto=update`. Делаем **S1+S2 одним PR**.

## Риски

1. **Прод-данные.** `numeric(19,8)` ↔ `double precision`: округление при конверсии не происходит (numeric вмещает больше precision). Безопасно.
2. **Hibernate validate.** Если хоть одна сущность забыта, билд упадёт при старте. Митигация: пройтись по всем `Double` в `entity/`.
3. **Envers.** `_aud` таблицы должны быть мигрированы синхронно — иначе при коммите ревизии будет ошибка вставки.
4. **Performance.** `numeric` арифметика медленнее `double`. Для нашего объёма транзакций — несущественно.
5. **Внешние интеграции.** Если есть JSON API, отдающий суммы — `BigDecimal` сериализуется как число. Возможна регрессия в клиентских интеграциях. Проверить через интеграционные тесты, если они есть.

## Тесты

- Unit: `ConversionsService.exchangeClient` → ручная проверка результатов с `setScale(2)` — проверка отсутствия дрейфа.
- Integration: создание Input на сумму `100000.5` → сохранение в БД → чтение → значение совпадает.
- Регрессия: суммы > 1e21 не появляются в шаблонах в e-нотации (не ожидаются в реальности, но добавить smoke-тест на рендер через `?string`).
- Билд `mvn clean verify` зелёный.

## Acceptance criteria

- [ ] Все денежные и курсовые поля в entities/forms/repositories/projections больше не используют `Double`, кроме явно разрешённого `Commission.percent`.
- [ ] Все затронутые DB и `_aud` колонки мигрированы на согласованный `numeric(19, 8)`.
- [ ] `mvn clean verify` проходит с `spring.jpa.hibernate.ddl-auto=validate`.
- [ ] В коде нет `new BigDecimal(double)` (использовать `BigDecimal.valueOf(d)` или `new BigDecimal(String)`); нет операторов `+ - * /` для денежных значений (только `BigDecimal.add/subtract/multiply/divide`).
- [ ] Все `divide` операции с `BigDecimal` имеют явные `scale` и `RoundingMode` (например `divide(other, 8, HALF_UP)`).
- [ ] Сервер отклоняет (валидацией формы / бизнес-проверкой):
  - суммы с недопустимым `scale` (> 8 знаков после запятой);
  - отрицательные суммы вне ledger-сценариев (где они допустимы — задокументировать список);
  - ноль там, где он запрещён (например, `sum = 0` в Input/Output/Conversion);
  - значения за пределами precision (`>= 10^11` для суммы при scale=8).
- [ ] Интеграционные тесты покрывают: input, output, crypto input/output, conversion, commission, history aggregation, Envers audit insert (через transactional revision).
- [ ] Миграционный тест: на копии БД с существующими `double precision` значениями (обычные значения, большие суммы, дробность > 2 и > 8 знаков) после применения миграции — `_aud` таблицы консистентны с основными, никаких NPE/overflow.
- [ ] UI/API regression: все суммы на пользовательских экранах рендерятся в decimal-нотации (без `e+`, без `E`), JSON контракт стабилен (числа сериализуются как числа, формат — десятичный, не научный).

## Открытые вопросы

- **Округление в БД:** хранить `numeric(19,8)` (single-source) или `numeric(19,2)` для фиата + `numeric(19,8)` для крипты (per-column)? — выбран первый вариант для простоты.
- **`Double percent`** в `Commission` и `CommissionForm` — оставляем `Double` (не деньги, можно потерпеть). Может быть мигрирован в отдельной задаче.
- **JS на стороне UI:** в `conversion.ftl` есть JS `formatNumber()` — он работает с `Number` и продолжит работать. UX не меняется в этом PR.
