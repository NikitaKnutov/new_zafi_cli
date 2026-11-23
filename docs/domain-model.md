# Доменная модель

## Перечень сущностей

| Сущность | Таблица | Описание |
|---|---|---|
| Employee | `employee` | Пользователь системы |
| Input | `input` | Пополнение (депозит) |
| Output | `output` | Вывод средств |
| Commission | `commission` | Комиссия по выводу |
| Conversion | `conversion` | Конверсия валют |
| History | `history` | Аудит-лог операций |
| BankRequisites | `bank_requisites` | Банковские реквизиты |
| CryptoRequisites | `crypto_requisites` | Криптокошелёк |
| CommonReference | `ref_common_reference` | Справочные данные |
| Attachment | `attachment` | Файловые вложения |

---

## Employee (Пользователь)

Представляет участника системы: клиента, брокера или администратора.

| Поле | Тип | Описание |
|---|---|---|
| email | String | Логин / email |
| phone | String | Номер телефона |
| password | String | Хэш пароля |
| fullName | String | Полное имя |
| enabled | Boolean | Активен ли аккаунт |
| isPhysical | Boolean | Физическое (true) или юридическое (false) лицо |
| role | SecurityRole | Основная роль |
| roles | Set\<SecurityRole\> | Дополнительные роли (many-to-many) |
| anketa | Attachment | Анкета / профиль (файл) |
| status | CommonReference | Статус аккаунта |

Реализует `UserDetails` (Spring Security). Поддерживает отслеживание срока действия пароля.

**Роли:**
- `ROLE_ADMIN` — полный доступ
- `ROLE_BROKER` — управление операциями клиентов
- `ROLE_CLIENT` — доступ только к своим данным

---

## Input (Пополнение)

Входящий перевод от клиента к брокеру.

| Поле | Тип | Описание |
|---|---|---|
| contractNumber | String | Номер договора |
| bill | String | Номер счёта |
| sum | BigDecimal | Сумма |
| currency | CommonReference | Валюта |
| comment | String | Комментарий |
| bankRequisites | BankRequisites | Реквизиты клиента (банк) |
| brokerBankRequisites | BankRequisites | Реквизиты брокера (банк) |
| purseRequisites | CryptoRequisites | Кошелёк клиента (крипто) |
| brokerPurseRequisites | CryptoRequisites | Кошелёк брокера (крипто) |
| history | History | Аудит-запись (1:1) |
| attachments | List\<Attachment\> | Подтверждающие документы |

**Типы (ActionType):** `INPUT` (банк), `CRYPTO_INPUT` (крипто)

**Статусы:** `NEW` → `CONFIRMED` → `EXECUTED` / `CANCELED`

---

## Output (Вывод средств)

Исходящий перевод от брокера к клиенту.

| Поле | Тип | Описание |
|---|---|---|
| contractNumber | String | Номер договора |
| bill | String | Номер счёта |
| sum | BigDecimal | Базовая сумма |
| currency | CommonReference | Валюта |
| comment | String | Комментарий |
| brokerageCommission | BigDecimal | Брокерская комиссия |
| otherCommission | BigDecimal | Прочие комиссии |
| totalCommission | BigDecimal | Итоговая комиссия |
| totalSum | BigDecimal | Итоговая сумма (sum - totalCommission) |
| bankRequisites | BankRequisites | Реквизиты клиента (банк) |
| brokerBankRequisites | BankRequisites | Реквизиты брокера (банк) |
| purseRequisites | CryptoRequisites | Кошелёк клиента (крипто) |
| brokerPurseRequisites | CryptoRequisites | Кошелёк брокера (крипто) |
| commissions | List\<Commission\> | Список комиссий (1:N) |
| history | History | Аудит-запись (1:1) |

**Типы (ActionType):** `OUTPUT` (банк), `CRYPTO_OUTPUT` (крипто)

**Статусы:** `NEW` → `CONFIRMED` → `EXECUTED` / `CANCELED`

---

## Commission (Комиссия)

Комиссионный сбор, привязанный к выводу (Output).

| Поле | Тип | Описание |
|---|---|---|
| type | CommonReference | Тип комиссии (справочник) |
| currency | CommonReference | Валюта комиссии |
| percent | BigDecimal | Процент |
| commissionSum | BigDecimal | Сумма комиссии |
| brokersCommission | Boolean | true = брокерская, false = прочая |
| comment | String | Комментарий |
| output | Output | Родительский вывод |

---

## Conversion (Конверсия)

Обмен валют: фиат↔фиат или фиат↔крипто.

| Поле | Тип | Описание |
|---|---|---|
| currentCurrency | CommonReference | Исходная валюта |
| targetCurrency | CommonReference | Целевая валюта |
| sum | BigDecimal | Исходная сумма |
| exchangeRate | BigDecimal | Курс обмена |
| resultSum | BigDecimal | Результирующая сумма |
| commissionSum | BigDecimal | Сумма комиссии за конвертацию |
| commissionCurrency | CommonReference | Валюта, в которой удержана комиссия |
| commissionSource | ConversionType | Сторона удержания комиссии: CURRENT или TARGET |
| currentIsCrypto | Boolean | Исходная валюта — крипто |
| targetIsCrypto | Boolean | Целевая валюта — крипто |
| marketRate | Boolean | Используется рыночный курс |
| reverseExchangeRate | Boolean | Обратный курс |
| currentBankRequisites | BankRequisites | Банк-источник |
| targetBankRequisites | BankRequisites | Банк-назначение |
| currentPurseRequisites | CryptoRequisites | Кошелёк-источник |
| targetPurseRequisites | CryptoRequisites | Кошелёк-назначение |

**Типы (ActionType):** `CONVERSION`, `CRYPTO_CONVERSION`

**Статусы:** `NEW` → `CONFIRMED` → `EXECUTED` / `CANCELED`

> При создании конверсии автоматически создаются **две** записи History: одна с типом `CURRENT` (списание), вторая с типом `TARGET` (зачисление).

Начисление комиссии за конвертацию временно отключено: фиксированная ставка равна `0%`. Механика выбора стороны удержания сохраняется для фиат→фиат (`CURRENT` или `TARGET`), но новые конвертации не уменьшают исходную или целевую сумму на комиссию. В History списание отражает полную исходную сумму, а зачисление — полную рассчитанную целевую сумму.

---

## History (История операций)

Единый аудит-лог всех финансовых движений в системе.

| Поле | Тип | Описание |
|---|---|---|
| currency | CommonReference | Валюта |
| sum | BigDecimal | Сумма |
| type | ActionType | Тип операции |
| status | HistoryStatus | Статус записи |
| client | Employee | Клиент |
| bankRequisites | BankRequisites | Банковские реквизиты |
| purseRequisites | CryptoRequisites | Крипто-реквизиты |
| input | Input | Связанное пополнение (1:1) |
| output | Output | Связанный вывод (1:1) |
| conversion | Conversion | Связанная конверсия |
| conversionType | ConversionType | CURRENT или TARGET |

**Статусы (HistoryStatus):** `PENDING`, `BLOCKED`, `EXECUTED`, `CANCELED`

**Типы операций (ActionType):**

| Значение | Описание |
|---|---|
| `INPUT` | Банковское пополнение |
| `CRYPTO_INPUT` | Крипто-пополнение |
| `OUTPUT` | Банковский вывод |
| `CRYPTO_OUTPUT` | Крипто-вывод |
| `CONVERSION` | Конверсия фиат↔фиат |
| `CRYPTO_CONVERSION` | Конверсия с крипто |
| `DISTILLATION_BANK` | Внутренний банковский перевод |
| `DISTILLATION_CRYPTO` | Внутренний крипто-перевод |

---

## BankRequisites (Банковские реквизиты)

| Поле | Тип | Описание |
|---|---|---|
| currentAccount | String | Расчётный счёт |
| biq | String | БИК / идентификатор банка |
| bankName | String | Название банка |
| swiftCode | String | SWIFT-код |
| country | String | Страна |
| city | String | Город |
| street | String | Улица |
| postCode | String | Почтовый индекс |
| building | String | Дом |
| office | String | Офис |
| currencies | Set\<CommonReference\> | Поддерживаемые валюты (M2M) |
| status | CommonReference | Статус реквизита |

---

## CryptoRequisites (Криптокошелёк)

| Поле | Тип | Описание |
|---|---|---|
| addressCrypto | String | Адрес кошелька |
| network | CommonReference | Блокчейн-сеть |
| cryptoType | CommonReference | Тип криптовалюты (BTC, ETH и т.д.) |
| currencies | Set\<CommonReference\> | Поддерживаемые валюты (M2M) |

---

## CommonReference (Справочник)

Иерархические справочные данные: валюты, статусы, типы комиссий, крипто-сети и т.д.

| Поле | Тип | Описание |
|---|---|---|
| title | String | Отображаемое название |
| code | String | Код (для программного использования) |
| enabled | Boolean | Активен ли элемент |
| parent | CommonReference | Родительский элемент (для иерархии) |
| type | CommonReferenceType | Тип справочника |

---

## Attachment (Вложение)

| Поле | Тип | Описание |
|---|---|---|
| originalFilename | String | Оригинальное имя файла |
| fileLocation | String | Путь к файлу на диске |
| uid | String | Уникальный идентификатор |
| description | String | Описание |

Используется как:
- подтверждающий документ к Input / Output
- анкета (профиль) сотрудника (`employee.anketa`)

---

## Схема связей между сущностями

```
Employee ──────────────────────────────────────────┐
    │                                               │
    ├── BankRequisites (M2M currencies)             │
    ├── CryptoRequisites (M2M currencies)           │
    └── Attachment (anketa)                         │
                                                    │
Input ──── BankRequisites / CryptoRequisites        │
    └──── History (1:1) ──── Employee ──────────────┘

Output ─── BankRequisites / CryptoRequisites
    ├──── Commission (1:N)
    └──── History (1:1)

Conversion ─── BankRequisites / CryptoRequisites (x2)
    └──── History (1:2, CURRENT + TARGET)
```
