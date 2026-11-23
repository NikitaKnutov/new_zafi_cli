CREATE TABLE IF NOT EXISTS ref_common_reference_type
(
    id    BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS ref_common_reference
(
    id        BIGSERIAL PRIMARY KEY,
    type_id   BIGINT       NOT NULL REFERENCES ref_common_reference_type (id),
    title     TEXT         NOT NULL,
    code      VARCHAR(255) NOT NULL,
    enabled   BOOLEAN DEFAULT TRUE,
    parent_id BIGINT REFERENCES ref_common_reference (id)
);

CREATE TABLE IF NOT EXISTS attachment
(
    id                BIGSERIAL PRIMARY KEY,
    created_at        TIMESTAMP    NOT NULL,
    updated_at        TIMESTAMP,
    original_filename VARCHAR(255) NOT NULL,
    file_location     VARCHAR(255) NOT NULL,
    uid               VARCHAR(255) NOT NULL,
    description       TEXT
);


CREATE TABLE IF NOT EXISTS security_role
(
    id    BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    code  VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS employee
(
    id                       BIGSERIAL PRIMARY KEY,
    created_at               TIMESTAMP WITHOUT TIME ZONE DEFAULT now()   NOT NULL,
    updated_at               TIMESTAMP WITHOUT TIME ZONE,
    email                    varchar(50)                                 NOT NULL,
    phone                    varchar(50)                                 NOT NULL,
    password                 VARCHAR(255)                                NOT NULL,
    enabled                  BOOLEAN                     DEFAULT TRUE,
    password_expiration_time TIMESTAMP                   DEFAULT now(),
    physical                 BOOLEAN                     DEFAULT FALSE,
    juridical                BOOLEAN                     DEFAULT FALSE,
    full_name                VARCHAR(255)                                NOT NULL,
    status_id                BIGINT references ref_common_reference (id) not null,
    anketa_id                BIGINT references attachment (id),
    role_id                  BIGINT REFERENCES security_role (id)        NOT NULL
);

CREATE TABLE IF NOT EXISTS revision
(
    id          BIGSERIAL PRIMARY KEY,
    "timestamp" BIGINT,
    auditor_id  BIGINT REFERENCES employee (id)
);

CREATE TABLE IF NOT EXISTS employee_aud AS TABLE employee;
ALTER TABLE employee_aud
    ADD COLUMN IF NOT EXISTS revtype SMALLINT;
ALTER TABLE employee_aud
    ADD COLUMN IF NOT EXISTS rev BIGINT REFERENCES revision (id);


INSERT INTO ref_common_reference_type (id, title)
VALUES (1, 'Статус'),
       (2, 'Валюта'),
       (3, 'Тип комиссии'),
       (4, 'Виртуальный Актив'),
       (5, 'Сети для криптовалют'),
       (6, 'Тип кошелька');

INSERT INTO ref_common_reference (type_id, code, title)
VALUES (1, '1', 'Новый'),
       (1, '2', 'Активен'),
       (1, '3', 'Деактивирован'),
       (1, 'NEW', 'Новый'),
       (1, 'CANCELED', 'Отклонен администратором'),
       (1, 'CANCELED_BY_CLIENT', 'Отклонен пользователем'),
       (1, 'CONFIRMED', 'Обратын брокером'),
       (1, 'CONFIRMED_BY_CLIENT', 'Подтвержден'),
       (1, 'EXECUTED', 'Исполнен'),
       (3, '1', 'Приход'),
       (3, '2', 'Уход ');


CREATE TABLE IF NOT EXISTS m2m_employee_security_role
(
    employee_id      BIGINT REFERENCES employee (id)      NOT NULL,
    security_role_id BIGINT REFERENCES security_role (id) NOT NULL
);

INSERT INTO security_role (code, title)
VALUES ('ROLE_ADMIN', 'Администратор'),
       ('ROLE_CLIENT', 'Клиент');

CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO employee (email, phone, password, full_name, status_id, role_id)
VALUES ('12345678901234',
        'admin',
        crypt('123456', gen_salt('bf')),
        'Adminov',
        (SELECT id FROM ref_common_reference WHERE code = '2' and type_id = 1),
        (SELECT id FROM security_role WHERE code = 'ROLE_ADMIN'));


create table input
(
    id                     BIGSERIAL PRIMARY KEY,
    created_at             TIMESTAMP                                   NOT NULL,
    updated_at             TIMESTAMP,
    created_by             BIGINT REFERENCES employee (id)             NOT NULL,
    updated_by             BIGINT REFERENCES employee (id),
    contract_number        VARCHAR(50)                                 not null,
    bill                   varchar(50)                                 not null,
    sum                    DOUBLE PRECISION                            not null,
    currency_id            BIGINT references ref_common_reference (id) not null,
    broker_bank_details_id BIGINT references ref_common_reference (id) not null,
    attachment_id          BIGINT references attachment (id)           not null,
    type                   varchar(255),
    comment                varchar(500),
    status_id              BIGINT references ref_common_reference (id) not null
);


CREATE TABLE IF NOT EXISTS input_aud AS TABLE input;
ALTER TABLE input_aud
    ADD COLUMN IF NOT EXISTS revtype SMALLINT;
ALTER TABLE input_aud
    ADD COLUMN IF NOT EXISTS rev BIGINT REFERENCES revision (id);


create table output
(
    id                     BIGSERIAL PRIMARY KEY,
    created_at             TIMESTAMP                                   NOT NULL,
    updated_at             TIMESTAMP,
    created_by             BIGINT REFERENCES employee (id)             NOT NULL,
    updated_by             BIGINT REFERENCES employee (id),
    contract_number        VARCHAR(50)                                 not null,
    bill                   varchar(50)                                 not null,
    sum                    DOUBLE PRECISION                            not null,
    brokerage_commission   DOUBLE PRECISION,
    other_commission       DOUBLE PRECISION,
    total_sum              DOUBLE PRECISION,
    total_commission       DOUBLE PRECISION,
    currency_id            BIGINT references ref_common_reference (id) not null,
    broker_bank_details_id BIGINT references ref_common_reference (id) not null,
    attachment_id          BIGINT references attachment (id)           not null,
    comment                varchar(500),
    type                   varchar(255),
    status_id              BIGINT references ref_common_reference (id) not null
);


CREATE TABLE IF NOT EXISTS output_aud AS TABLE output;
ALTER TABLE output_aud
    ADD COLUMN IF NOT EXISTS revtype SMALLINT;
ALTER TABLE output_aud
    ADD COLUMN IF NOT EXISTS rev BIGINT REFERENCES revision (id);

CREATE TABLE IF NOT EXISTS security_sidebar
(
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    icon        VARCHAR(255),
    href        VARCHAR(255) NOT NULL,
    count_href  VARCHAR(255) NOT NULL,
    position    INTEGER,
    uri_pattern VARCHAR(255) NOT NULL
);

INSERT INTO security_sidebar (position, title, href, count_href, uri_pattern)
VALUES (10, 'Новый', '/input', '/api/input/count', '/input'),
       (20, 'Отклонен администратором', '/input/canceled', '/api/input/canceled-count', '/input'),
       (30, 'Обработан брокером', '/input/confirmed', '/api/input/confirmed-count', '/input'),
       (60, 'Исполнен', '/input/executed', '/api/input/executed-count', '/input'),
       (10, 'Новый', '/output', '/api/output/count', '/output'),
       (20, 'Отклонен администратором', '/output/canceled', '/api/output/canceled-count', '/output'),
       (30, 'Обработан брокером', '/output/confirmed', '/api/output/confirmed-count', '/output'),
       (40, 'Подтвержден', '/output/confirmed-by-client', '/api/output/confirmed-by-client-count', '/output'),
       (50, 'Отклонен пользовательем ', '/output/canceled-by-client', '/api/output/canceled-by-client-count',
        '/output'),
       (60, 'Исполнен', '/output/executed', '/api/output/executed-count', '/output');

INSERT INTO security_sidebar (position, title, href, count_href, uri_pattern)
VALUES (10, 'Новый', '/crypto/input', '/api/crypto/input/count', '/crypto/input'),
       (20, 'Отклонен администратором', '/crypto/input/canceled', '/api/crypto/input/canceled-count', '/crypto/input'),
       (30, 'Обработан брокером', '/crypto/input/confirmed', '/api/crypto/input/confirmed-count', '/crypto/input'),
       (60, 'Исполнен', '/crypto/input/executed', '/api/crypto/input/executed-count', '/crypto/input'),
       (10, 'Новый', '/crypto/output', '/api/crypto/output/count', '/crypto/output'),
       (20, 'Отклонен администратором', '/crypto/output/canceled', '/api/crypto/output/canceled-count',
        '/crypto/output'),
       (30, 'Обработан брокером', '/crypto/output/confirmed', '/api/crypto/output/confirmed-count', '/crypto/output'),
       (40, 'Подтвержден', '/crypto/output/confirmed-by-client', '/api/crypto/output/confirmed-by-client-count',
        '/crypto/output'),
       (50, 'Отклонен пользовательем ', '/crypto/output/canceled-by-client',
        '/api/crypto/output/canceled-by-client-count',
        '/crypto/output'),
       (60, 'Исполнен', '/crypto/output/executed', '/api/crypto/output/executed-count', '/crypto/output');

INSERT INTO security_sidebar (position, title, href, count_href, uri_pattern)
VALUES (10, 'В обработке', '/conversion/new', '/api/conversion/new/count', '/conversion'),
       (20, 'Отклонен', '/conversion/canceled', '/api/conversion/canceled/count', '/conversion'),
       (30, 'Исполнен', '/conversion/executed', '/api/conversion/executed/count', '/conversion');


CREATE TABLE IF NOT EXISTS m2m_security_sidebar_security_role
(
    role_id    BIGINT REFERENCES security_role    NOT NULL,
    sidebar_id BIGINT REFERENCES security_sidebar NOT NULL
);

insert into m2m_security_sidebar_security_role(sidebar_id, role_id)
select id, (select id from security_role where code = 'ROLE_ADMIN')
from security_sidebar
union
select id, (select id from security_role where code = 'ROLE_CLIENT')
from security_sidebar;