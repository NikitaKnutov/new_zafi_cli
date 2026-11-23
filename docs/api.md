# API — Контроллеры и эндпоинты

Все эндпоинты, кроме `/auth/**` и `/assets/**`, требуют аутентификации.

Контроллеры делятся на два типа:
- **@Controller** — возвращают Freemarker-шаблон или редирект
- **@RestController** — возвращают JSON

---

## Денежные значения в формах

Все денежные значения между браузером и backend передаются как текст (`String`), а не как HTML `number` и не как `BigDecimal` в form DTO.

Это относится к суммам пополнений, выводов, комиссий, конверсий и внутренних переводов:
- `sum`
- `currentSum`
- `targetSum`
- `exchangeRate`
- `resultSum`
- `brokerageCommission`
- `otherCommission`
- `totalSum`
- `totalCommission`
- `commissionSum`
- `commissionSource`

`commissionSource` не является денежным значением, но передаётся рядом с полями конверсии/комиссии и используется для form binding комиссии конверсии.

На frontend денежные поля рендерятся как `type="text"` с `inputmode="decimal"`. Пользователь может вводить десятичный разделитель как запятую или точку. Перед отправкой формы общий скрипт `assets/js/core/money-format.js` нормализует значение в строку с точкой.

Frontend-расчеты денежных значений выполняются через `assets/js/core/money-decimal.js`. Этот слой хранит decimal как `BigInt`-коэффициент и scale, выполняет операции без `Number` и округляет по правилу `HALF_UP`, чтобы live-preview на формах конверсии и комиссий совпадал с backend `BigDecimal`-логикой.

На backend form DTO хранят эти поля как `String`. Преобразование в `BigDecimal` выполняется явно внутри приложения через `MoneyValue.parse(...)` или методы form DTO вида `getSumAmount()`, `getCurrentSumAmount()`, `getTotalCommissionAmount()`. Entity и БД продолжают хранить деньги как `BigDecimal` / numeric.

Пример POST form value:

```text
sum=10000000.00
exchangeRate=0.93
```

Для ручной проверки можно ввести `10000000,00` в форме: до сохранения значение должно пройти клиентскую и серверную нормализацию, а в доменной модели сохраниться как `BigDecimal("10000000.00")`.

---

## Аутентификация (`/auth`)

### GET /auth/login
- Ответ: шаблон `auth/login`
- Параметры: `error` (Boolean, опционально) — показывает сообщение об ошибке
- Описание: Страница входа в систему

### GET /auth/registration
- Ответ: шаблон `auth/registration`
- Описание: Форма регистрации нового пользователя

### POST /auth/registration
- Параметры: `EmployeeForm` (форма)
- Ответ: редирект на `/auth/login` при успехе, обратно на форму при ошибках валидации
- Описание: Создание новой учётной записи

### POST /auth/api/send-registration-email
- Тип: REST
- Параметры (JSON): `recaptchaToken`, `type`, `fio`, `phone`, `email`, `comment`
- Ответ (JSON): `{ success: boolean, error: string }`
- Описание: Отправка заявки на регистрацию менеджеру. Требует валидный reCAPTCHA-токен

### GET /auth/logout
- Ответ: редирект на `/auth/login`
- Описание: Выход из системы

---

## Главная страница (`/`)

### GET /
- Доступ: все роли
- Ответ:
  - `ROLE_ADMIN` → редирект на `/employee`
  - `ROLE_BROKER` → редирект на `/commissions`
  - остальные → шаблон `home` с балансами банковских и крипто-счетов
- Описание: Дашборд. Поведение зависит от роли пользователя

---

## Пополнения — банк (`/input`)

### GET /input
- Ответ: шаблон `input/list` (статус: NEW)
- Описание: Список новых заявок на пополнение

### GET /input/confirmed
- Ответ: шаблон `input/list` (статус: CONFIRMED)

### GET /input/executed
- Ответ: шаблон `input/list` (статус: EXECUTED)

### GET /input/canceled
- Ответ: шаблон `input/list` (статус: CANCELED)

### GET /input/create
- Ответ: шаблон `input/create` с формой и доступными банковскими счетами
- Описание: Форма создания заявки на пополнение

### POST /input/create
- Параметры: `InputForm` (форма)
- Ответ: редирект на `/input`
- Описание: Создание новой заявки на пополнение

### GET /input/confirm
- Параметры: `id` (идентификатор Input)
- Ответ: шаблон `input/edit`
- Описание: Форма подтверждения пополнения (для брокера)

### POST /input/confirm
- Параметры: `id`, `EditInputForm` (форма)
- Ответ: редирект на `/input`
- Описание: Подтверждение пополнения

### GET /input/execute
- Параметры: `id`
- Ответ: редирект на `/input/executed`
- Описание: Исполнение пополнения

### GET /input/cancel
- Параметры: `id`
- Ответ: редирект на `/input/confirmed`
- Описание: Отмена пополнения

### GET /input/confirm-by-client
- Параметры: `id`
- Ответ: редирект на `/input/confirmed`
- Описание: Клиент подтверждает пополнение

### GET /input/cancel-by-client
- Параметры: `id`
- Ответ: редирект на `/input/confirmed`
- Описание: Клиент отменяет пополнение

### GET /input/view
- Параметры: `id`
- Ответ: шаблон `input/view` (только просмотр)
- Описание: Детали пополнения

---

## Выводы — банк (`/output`)

### GET /output
- Ответ: шаблон `output/list` (статус: NEW)

### GET /output/confirmed
- Ответ: шаблон `output/list` (статус: CONFIRMED)

### GET /output/confirmed-by-client
- Ответ: шаблон `output/list` (подтверждённые клиентом)

### GET /output/canceled
- Ответ: шаблон `output/list` (статус: CANCELED)

### GET /output/canceled-by-client
- Ответ: шаблон `output/list` (отменённые клиентом)

### GET /output/executed
- Ответ: шаблон `output/list` (статус: EXECUTED)

### GET /output/create
- Ответ: шаблон `output/create` с формой
- Описание: Форма создания вывода

### POST /output/create
- Параметры: `OutputForm` (форма)
- Ответ: редирект на `/output`
- Описание: Создание заявки на вывод

### GET /output/confirm
- Параметры: `id`
- Ответ: шаблон `output/edit`
- Описание: Форма подтверждения вывода с расчётом комиссий

### POST /output/confirm
- Параметры: `id`, `EditOutputForm` (форма)
- Ответ: редирект на `/output`
- Описание: Подтверждение вывода и сохранение комиссий

### GET /output/execute
- Параметры: `id`
- Ответ: редирект на `/output/executed`
- Описание: Исполнение вывода

### GET /output/cancel
- Параметры: `id`
- Ответ: редирект на `/output/confirmed`

### GET /output/confirm-by-client
- Параметры: `id`
- Ответ: редирект на `/output/confirmed`

### GET /output/cancel-by-client
- Параметры: `id`
- Ответ: редирект на `/output/confirmed`

### GET /output/view
- Параметры: `id`
- Ответ: шаблон `output/view` (только просмотр)

---

## Пополнения — крипто (`/crypto/input`)

Аналогичен банковскому `/input`, но для криптовалютных операций.

### GET /crypto/input — список (NEW)
### GET /crypto/input/confirmed — CONFIRMED
### GET /crypto/input/executed — EXECUTED
### GET /crypto/input/canceled — CANCELED
### GET /crypto/input/create — форма создания
### POST /crypto/input/create — создание
### GET /crypto/input/confirm — форма подтверждения
### POST /crypto/input/confirm — подтверждение
### GET /crypto/input/execute — исполнение
### GET /crypto/input/cancel — отмена
### GET /crypto/input/confirm-by-client — подтверждение клиентом
### GET /crypto/input/cancel-by-client — отмена клиентом
### GET /crypto/input/view — просмотр деталей

---

## Выводы — крипто (`/crypto/output`)

Аналогичен банковскому `/output`, но для криптовалютных операций.

### GET /crypto/output — список (NEW)
### GET /crypto/output/confirmed — CONFIRMED
### GET /crypto/output/confirmed-by-client
### GET /crypto/output/canceled — CANCELED
### GET /crypto/output/canceled-by-client
### GET /crypto/output/executed — EXECUTED
### GET /crypto/output/create — форма создания
### POST /crypto/output/create — создание
### GET /crypto/output/confirm — форма подтверждения
### POST /crypto/output/confirm — подтверждение
### GET /crypto/output/execute — исполнение
### GET /crypto/output/cancel — отмена
### GET /crypto/output/confirm-by-client
### GET /crypto/output/cancel-by-client
### GET /crypto/output/view — просмотр деталей

---

## Конверсии (`/conversion`)

### Комиссия конверсии

Backend при создании и исполнении конверсии заново рассчитывает `resultSum`, `commissionSum`, `commissionCurrency` и `commissionSource`. Отправленный браузером `resultSum` считается только preview-значением и не является авторитетным.

Начисление комиссии за конвертацию временно отключено: фиксированная ставка равна `0%`. Для фиат→фиат форма всё ещё может отправлять `commissionSource = CURRENT` или `TARGET`, но новые конвертации не уменьшают исходную или целевую сумму на комиссию. Крипто→крипто конверсия не поддерживается.

При создании клиентской заявки с рыночным курсом можно не передавать курс и результат до исполнения. Исполнение требует уже разрешённый положительный курс.

### GET /conversion
- Ответ: шаблон `conversion/conversion`
- Описание: Форма конверсии для брокера

### POST /conversion
- Параметры: `ConversionForm`
- Ответ: редирект на `/conversion/executed`
- Описание: Немедленное выполнение конверсии (статус сразу EXECUTED)

### GET /conversion/client
- Ответ: шаблон `conversion/conversionClient` с балансами клиента
- Описание: Форма создания заявки на конверсию для клиента

### POST /conversion/client
- Параметры: `ConversionForm`
- Ответ: редирект на `/conversion/new`
- Описание: Создание заявки на конверсию клиентом (статус NEW)

### GET /conversion/execute
- Параметры: `id`
- Ответ: шаблон `conversion/edit`
- Описание: Форма исполнения конверсии (для брокера)

### POST /conversion/execute
- Параметры: `id`, `ConversionForm`
- Ответ: редирект на `/conversion/executed`
- Описание: Исполнение заявки на конверсию

### GET /conversion/cancel
- Параметры: `id`
- Ответ: редирект на `/conversion/canceled`
- Описание: Отмена конверсии

### GET /conversion/{status}
- Параметры: `status` (new / executed / canceled)
- Ответ: шаблон `conversion/requests`
- Описание: Список конверсий по статусу

### GET /conversion/view
- Параметры: `id`
- Ответ: шаблон `conversion/view`
- Описание: Детали конверсии (только просмотр)

---

## Комиссии (`/commissions`)

### GET /commissions
- Доступ: ROLE_BROKER, ROLE_ADMIN
- Ответ: шаблон `commissions/index` со списком `BrokerCommissionView` (проекция с полями `bankName`, `address`, `currencyTitle`, `amount`)
- Описание: Сводка брокерских комиссий по реквизитам и валютам

---

## Реквизиты (`/requisites`)

### Банковские реквизиты

| Метод | URL | Описание |
|---|---|---|
| GET | `/requisites/bank` | Список банковских реквизитов |
| GET | `/requisites/bank/create` | Форма добавления |
| POST | `/requisites/bank/create` | Создание |
| GET | `/requisites/bank/edit?id=` | Форма редактирования |
| POST | `/requisites/bank/edit?id=` | Сохранение изменений |
| GET | `/requisites/bank/view?id=` | Просмотр (read-only) |
| GET | `/requisites/bank/details/{id}?currency=` | Детали счёта с балансом |
| GET | `/requisites/bank/distillation/{id}` | Форма внутреннего перевода |
| POST | `/requisites/bank/distillation/{id}` | Выполнение внутреннего перевода |

### Крипто-реквизиты

| Метод | URL | Описание |
|---|---|---|
| GET | `/requisites/crypto` | Список крипто-кошельков |
| GET | `/requisites/crypto/create` | Форма добавления |
| POST | `/requisites/crypto/create` | Создание |
| GET | `/requisites/crypto/edit?id=` | Форма редактирования |
| POST | `/requisites/crypto/edit?id=` | Сохранение изменений |
| GET | `/requisites/crypto/view?id=` | Просмотр (read-only) |
| GET | `/requisites/crypto/details/{id}?currency=` | Детали кошелька с балансом |
| GET | `/requisites/crypto/distillation/{id}` | Форма внутреннего перевода |
| POST | `/requisites/crypto/distillation/{id}` | Выполнение внутреннего перевода |

---

## Сотрудники (`/employee`)

> Требуется роль `ROLE_ADMIN`

| Метод | URL | Описание |
|---|---|---|
| GET | `/employee` | Список всех сотрудников |
| GET | `/employee/create` | Форма создания |
| POST | `/employee/create` | Создание сотрудника |
| GET | `/employee/edit?id=` | Форма редактирования |
| POST | `/employee/edit?id=` | Сохранение изменений |
| GET | `/employee/change-password?id=` | Форма смены пароля |
| POST | `/employee/change-password?id=` | Смена пароля |
| GET | `/employee/activate?id=` | Активация аккаунта |
| GET | `/employee/deactivate?id=` | Деактивация аккаунта |

---

## История операций (`/expulsion`)

### GET /expulsion
- Ответ: шаблон `expulsion/index` с историей и фильтром
- Описание: Просмотр истории всех операций с балансами счетов

### POST /expulsion
- Параметры: `ExpulsionFilter` (dateFrom, dateTo, employeeId)
- Ответ: шаблон `expulsion/index` с отфильтрованными данными
- Описание: Фильтрация истории по дате и сотруднику

### GET /expulsion/export
- Параметры:
  - `format` (`excel` по умолчанию или `pdf`)
  - `dateFrom`, `dateTo` в формате `dd.MM.yyyy`
  - `employee` — идентификатор сотрудника для фильтрации (опционально)
- Ответ:
  - `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet` для Excel
  - `application/pdf` для PDF
- Описание: Экспорт отфильтрованной истории операций в `.xlsx` или `.pdf`.
- Заголовок `Content-Disposition` использует UTF-8 кодирование имени файла, поэтому русское имя `история_операций_<дата>` безопасно передается в HTTP-заголовке.

---

## Справочники (`/common-reference`)

| Метод | URL | Описание |
|---|---|---|
| GET | `/common-reference` | Список элементов справочника |
| GET | `/common-reference/create` | Форма создания |
| POST | `/common-reference/create` | Создание элемента |
| GET | `/common-reference/edit?id=` | Форма редактирования |
| POST | `/common-reference/edit?id=` | Сохранение изменений |

---

## REST API — Справочники (`/reference`)

Используются преимущественно для динамической загрузки данных в формах (select-поля).

> Все эндпоинты возвращают `PagedResources<SelectOptionResource>` (JSON).
> Поддерживают пагинацию и QueryDSL-фильтры через параметры запроса.

| URL | Описание |
|---|---|
| `GET /reference/employee` | Список сотрудников |
| `GET /reference/security-role` | Список ролей |
| `GET /reference/bank/requisites` | Банковские реквизиты текущего пользователя |
| `GET /reference/crypto/requisites` | Крипто-реквизиты текущего пользователя |
| `GET /reference/broker/bank/requisites` | Банковские реквизиты брокера |
| `GET /reference/broker/crypto/requisites` | Крипто-реквизиты брокера |
| `GET /reference/common-reference` | Общие справочники |
| `GET /reference/common-reference-type` | Типы справочников |
| `GET /reference/common-reference-parent` | Родительские элементы справочников |
| `GET /reference/client-currency` | Доступные валюты клиента |
| `GET /reference/client-purse` | Кошельки клиента |
| `GET /reference/empty-list` | Пустой список (fallback) |

---

## Внутренний REST API — DataTable (`/api`)

Используется фронтендом для асинхронной загрузки данных в табличные представления (DataTables). Все эндпоинты требуют аутентификации.

> Эти контроллеры не предназначены для внешнего использования — они обслуживают list-страницы внутри приложения.

### Пополнения — банк (`/api/input`)

| Метод | URL | Описание |
|---|---|---|
| POST | `/api/input/table` | Данные таблицы (NEW) |
| POST | `/api/input/table-confirmed` | Данные таблицы (CONFIRMED) |
| POST | `/api/input/table-canceled` | Данные таблицы (CANCELED) |
| POST | `/api/input/table-executed` | Данные таблицы (EXECUTED) |
| POST | `/api/input/table-confirmed-by-client` | Данные таблицы (подтверждённые клиентом) |
| POST | `/api/input/table-canceled-by-client` | Данные таблицы (отменённые клиентом) |
| GET | `/api/input/count` | Кол-во новых |
| GET | `/api/input/count/all` | Общее кол-во |
| GET | `/api/input/confirmed-count` | Кол-во подтверждённых |
| GET | `/api/input/canceled-count` | Кол-во отменённых |
| GET | `/api/input/executed-count` | Кол-во исполненных |
| GET | `/api/input/confirmed-by-client-count` | Кол-во подтверждённых клиентом |
| GET | `/api/input/canceled-by-client-count` | Кол-во отменённых клиентом |

### Выводы — банк (`/api/output`)

Симметричный набор эндпоинтов аналогично `/api/input`.

### Пополнения — крипто (`/api/crypto/input`)

Симметричный набор эндпоинтов аналогично `/api/input`.

### Выводы — крипто (`/api/crypto/output`)

Симметричный набор эндпоинтов аналогично `/api/input`.

### Конверсии (`/api/conversion`)

| Метод | URL | Описание |
|---|---|---|
| POST | `/api/conversion/{status}` | Данные таблицы по статусу |
| GET | `/api/conversion/{status}/count` | Кол-во конверсий по статусу |

### Сотрудники (`/api/employee`)

| Метод | URL | Описание |
|---|---|---|
| POST | `/api/employee/table` | Данные таблицы сотрудников |
| GET | `/api/employee` | Данные одного сотрудника по id |

### Реквизиты (`/api/requisites`)

| Метод | URL | Описание |
|---|---|---|
| POST | `/api/requisites/bank/table` | Данные таблицы банковских реквизитов |
| POST | `/api/requisites/crypto/table` | Данные таблицы крипто-реквизитов |
| GET | `/api/requisites` | История операций по реквизиту (банк или крипто) |

### Справочники (`/api/common-reference`)

| Метод | URL | Описание |
|---|---|---|
| POST | `/api/common-reference/table` | Данные таблицы справочников |

### Вложения (`/api/attachment`)

| Метод | URL | Описание |
|---|---|---|
| GET | `/api/attachment/img/{attachment}/{uid}` | Получить изображение по UID |
| GET | `/api/attachment/{uid}` | Получить файл по UID |
