# Спецификация: Техническая документация Zafiran Client

**Дата:** 2026-03-31
**Статус:** Реализовано
**Язык документации:** Русский

---

## Контекст

Zafiran Client — финансовая система управления брокерскими операциями (Spring Boot 2.1.1, PostgreSQL, Redis, Freemarker). До создания этого спека проект не имел никакой документации. Цель — создать техническую документацию для разработчиков.

---

## Требования

- **Тип:** Техническая (для разработчиков)
- **Язык:** Русский
- **Детализация БД:** Минимальная (список таблиц без деталей колонок)
- **API:** Подробное описание всех эндпоинтов
- **Getting Started:** Не включается

---

## Структура документации

```
docs/
├── README.md           — обзор проекта, стек, ссылки на разделы
├── architecture.md     — архитектурные слои, базовые сущности, паттерны
├── domain-model.md     — все доменные сущности с полями и связями
├── api.md              — все HTTP-эндпоинты по контроллерам
├── database.md         — таблицы БД, связи, аудит-таблицы
└── security.md         — роли, Spring Security, Hibernate Envers
```

---

## Охваченные контроллеры в api.md

1. AuthController (`/auth`) — вход, регистрация, выход
2. HomeController (`/`) — дашборд с ролевым редиректом
3. InputController (`/input`) — банковские пополнения
4. OutputController (`/output`) — банковские выводы
5. CryptoInputController (`/crypto/input`) — крипто-пополнения
6. CryptoOutputController (`/crypto/output`) — крипто-выводы
7. ConversionController (`/conversion`) — конверсии валют
8. CommissionsController (`/commissions`) — сводка комиссий
9. RequisitesController (`/requisites`) — банковские и крипто-реквизиты
10. EmployeeController (`/employee`) — управление сотрудниками (ROLE_ADMIN)
11. ExpulsionController (`/expulsion`) — история операций и экспорт
12. CommonReferenceController (`/common-reference`) — справочники
13. ReferenceController REST (`/reference`) — JSON API для форм
14. Send REST (`/auth/api`) — отправка заявки на регистрацию

---

## Доменные сущности в domain-model.md

Employee, Input, Output, Commission, Conversion, History,
BankRequisites, CryptoRequisites, CommonReference, Attachment

---

## Решения по дизайну

- **Вариант A** (монолитный, с отдельными файлами по разделам) выбран как баланс между навигацией и простотой поддержки
- Каждый файл самодостаточен и может читаться независимо
- Схема связей включена в domain-model.md в текстовом ASCII-формате
- Enum-типы (ActionType, HistoryStatus и т.д.) описаны в таблицах прямо в domain-model.md
