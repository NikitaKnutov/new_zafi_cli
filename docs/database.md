# Структура базы данных

## Список таблиц

### Пользователи и роли

| Таблица | Описание |
|---|---|
| `employee` | Пользователи системы (клиенты, брокеры, администраторы) |
| `security_role` | Роли авторизации (ROLE_ADMIN, ROLE_BROKER, ROLE_CLIENT) |
| `employee_roles` | Связь сотрудников с дополнительными ролями (M2M) |

### Реквизиты

| Таблица | Описание |
|---|---|
| `bank_requisites` | Банковские счета (клиентов и брокеров) |
| `crypto_requisites` | Криптовалютные кошельки |
| `m2m_bank_currency` | Поддерживаемые валюты для банковского счёта (M2M) |
| `m2m_purse_currency` | Поддерживаемые валюты для криптокошелька (M2M) |

### Финансовые операции

| Таблица | Описание |
|---|---|
| `input` | Пополнения (банковские и крипто-депозиты) |
| `output` | Выводы средств (банковские и крипто) |
| `conversion` | Конверсии валют |
| `commission` | Комиссии по выводам |
| `history` | Единый аудит-лог всех финансовых движений |

### Вспомогательные

| Таблица | Описание |
|---|---|
| `attachment` | Файловые вложения (документы, анкеты) |
| `ref_common_reference_type` | Типы справочников |
| `ref_common_reference` | Иерархические справочные данные (валюты, статусы, сети и т.д.) |

### Аудит (Hibernate Envers)

| Таблица | Описание |
|---|---|
| `revision` | Метаданные каждой ревизии (время, автор изменения) |
| `employee_aud` | История изменений сущности Employee |

> Hibernate Envers автоматически создаёт таблицы `*_aud` для всех аудируемых сущностей при каждом изменении записи.

---

## Основные связи

```
employee ──────────────────────────────────────────────┐
    │                                                   │
    ├── employee_roles (M2M) ──── security_role         │
    ├── bank_requisites ──── m2m_bank_currency ─┐       │
    └── crypto_requisites ── m2m_purse_currency ┴── ref_common_reference
                                                        │
input ──── bank_requisites / crypto_requisites          │
    └──── history ──── employee ────────────────────────┘

output ─── bank_requisites / crypto_requisites
    ├──── commission (1:N)
    └──── history (1:1)

conversion ─── bank_requisites / crypto_requisites (x2)
    └──── history (1:2, CURRENT + TARGET)

attachment ─── input / output / employee
```

Вложения для операций `input` и `output` необязательны: заявки можно создать без записи в `attachment`, а `attachment_id` в этих таблицах и их audit-таблицах допускает `NULL`.

---

## Справочные данные (ref_common_reference)

Таблица `ref_common_reference` хранит иерархические записи, сгруппированные по типу (`ref_common_reference_type`). Используется для:

| Применение | Примеры значений |
|---|---|
| Валюты | USD, EUR, BTC, ETH, KGS |
| Статусы | NEW, CONFIRMED, EXECUTED, CANCELED |
| Типы комиссий | Брокерская, Банковская, Прочая |
| Типы криптовалют | Bitcoin, Ethereum, USDT |
| Блокчейн-сети | ERC-20, TRC-20, BEP-20 |

---

## Управление миграциями

Схема БД версионируется через **Flyway**. Файлы миграций расположены в:

```
src/main/resources/db/migration/
```

Flyway автоматически применяет новые миграции при старте приложения в порядке возрастания версий.
