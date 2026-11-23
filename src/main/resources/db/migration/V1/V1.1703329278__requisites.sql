create table if not exists bank_requisites
(
    id              BIGSERIAL PRIMARY KEY,
    created_at      TIMESTAMP                       NOT NULL,
    updated_at      TIMESTAMP,
    created_by      BIGINT REFERENCES employee (id) NOT NULL,
    updated_by      BIGINT REFERENCES employee (id),
    current_account varchar(255)                    NOT NULL,
    biq             BIGINT, 
    bank_name       varchar(255)                    not null,
    swift_code      varchar(255),
    country         text                            not null,
    city            text                            not null,
    street          text                            not null,
    post_code       text,
    building        text                            not null,
    office          text                            not null,
    status          boolean                         not null,
    comment         varchar(500)
);

create table if not exists crypto_requisites
(
    id             BIGSERIAL PRIMARY KEY,
    created_at     TIMESTAMP                                   NOT NULL,
    updated_at     TIMESTAMP,
    created_by     BIGINT REFERENCES employee (id)             NOT NULL,
    updated_by     BIGINT REFERENCES employee (id),
    address_crypto varchar(255)                                NOT NULL,
    network        BIGINT references ref_common_reference (id) NOT NULL,
    crypto_type    BIGINT references ref_common_reference (id) NOT NULL,
    comment        varchar(500)
);

create table if not exists m2m_bank_currency
(
    bank_id     BIGINT references bank_requisites (id)      NOT NULL,
    currency_id BIGINT references ref_common_reference (id) NOT NULL
);

create table if not exists m2m_purse_currency
(
    purse_id    BIGINT references crypto_requisites (id)    NOT NULL,
    currency_id BIGINT references ref_common_reference (id) NOT NULL
);

CREATE TABLE IF NOT EXISTS bank_requisites_aud AS TABLE bank_requisites;
CREATE TABLE IF NOT EXISTS crypto_requisites_aud AS TABLE crypto_requisites;

ALTER TABLE bank_requisites_aud
    ADD COLUMN IF NOT EXISTS revtype SMALLINT,
    ADD COLUMN IF NOT EXISTS rev     BIGINT REFERENCES revision (id);

ALTER TABLE crypto_requisites_aud
    ADD COLUMN IF NOT EXISTS revtype SMALLINT,
    ADD COLUMN IF NOT EXISTS rev     BIGINT REFERENCES revision (id);


create table if not exists history
(
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMP WITHOUT TIME ZONE DEFAULT now()   NOT NULL,
    updated_at    TIMESTAMP WITHOUT TIME ZONE,
    currency_id   BIGINT REFERENCES ref_common_reference (id) not null,
    sum           DOUBLE PRECISION                            NOT NULL,
    type          varchar(255),
    client_id     BIGINT REFERENCES employee (id)             not null,
    status        varchar(255),
    additional_id BIGINT,
    conversion_type varchar(255)
);


alter table input
    add column if not exists history_id BIGINT references history (id);

alter table output
    add column if not exists history_id BIGINT references history (id);

alter table input_aud
    add column if not exists history_id BIGINT references history (id);

alter table output_aud
    add column if not exists history_id BIGINT references history (id);

create table if not exists commission
(
    id                 BIGSERIAL PRIMARY KEY,
    created_at         TIMESTAMP                                   NOT NULL,
    updated_at         TIMESTAMP,
    created_by         BIGINT REFERENCES employee (id)             NOT NULL,
    updated_by         BIGINT REFERENCES employee (id),
    type_id            BIGINT REFERENCES ref_common_reference (id) not null,
    percent            double precision                            not null,
    commission_sum     double precision                            not null,
    comment            text,
    brokers_commission boolean                                     not null,
    currency_id        BIGINT REFERENCES ref_common_reference (id) not null,
    output_id          BIGINT REFERENCES output (id)               not null,
    action_type        varchar(50)
);

CREATE TABLE IF NOT EXISTS commission_aud AS TABLE commission;

ALTER TABLE commission_aud
    ADD COLUMN IF NOT EXISTS revtype SMALLINT,
    ADD COLUMN IF NOT EXISTS rev     BIGINT REFERENCES revision (id);



alter table commission
    add column if not exists bank_requisites        BIGINT references bank_requisites (id),
    add column if not exists broker_bank_requisites BIGINT references bank_requisites (id);

alter table commission_aud
    add column if not exists bank_requisites        BIGINT references bank_requisites (id),
    add column if not exists broker_bank_requisites BIGINT references bank_requisites (id);

alter table history
    add column if not exists bank_requisites        BIGINT references bank_requisites (id),
    add column if not exists broker_bank_requisites BIGINT references bank_requisites (id);

alter table output
    add column if not exists bank_requisites        BIGINT references bank_requisites (id),
    add column if not exists broker_bank_requisites BIGINT references bank_requisites (id);

alter table output_aud
    add column if not exists bank_requisites        BIGINT references bank_requisites (id),
    add column if not exists broker_bank_requisites BIGINT references bank_requisites (id);

alter table input
    add column if not exists bank_requisites        BIGINT references bank_requisites (id),
    add column if not exists broker_bank_requisites BIGINT references bank_requisites (id);

alter table input_aud
    add column if not exists bank_requisites        BIGINT references bank_requisites (id),
    add column if not exists broker_bank_requisites BIGINT references bank_requisites (id);

alter table commission
    add column if not exists purse_requisites        BIGINT references crypto_requisites (id),
    add column if not exists broker_purse_requisites BIGINT references crypto_requisites (id);

alter table commission_aud
    add column if not exists purse_requisites        BIGINT references crypto_requisites (id),
    add column if not exists broker_purse_requisites BIGINT references crypto_requisites (id);

alter table history
    add column if not exists purse_requisites        BIGINT references crypto_requisites (id),
    add column if not exists broker_purse_requisites BIGINT references crypto_requisites (id);

alter table output
    add column if not exists purse_requisites        BIGINT references crypto_requisites (id),
    add column if not exists broker_purse_requisites BIGINT references crypto_requisites (id);

alter table output_aud
    add column if not exists purse_requisites        BIGINT references crypto_requisites (id),
    add column if not exists broker_purse_requisites BIGINT references crypto_requisites (id);

alter table input
    add column if not exists purse_requisites        BIGINT references crypto_requisites (id),
    add column if not exists broker_purse_requisites BIGINT references crypto_requisites (id);

alter table input_aud
    add column if not exists purse_requisites        BIGINT references crypto_requisites (id),
    add column if not exists broker_purse_requisites BIGINT references crypto_requisites (id);

alter table input
    alter column broker_bank_details_id drop not null;

alter table output
    alter column broker_bank_details_id drop not null;


create table if not exists conversion
(
    id                           BIGSERIAL PRIMARY KEY,
    created_at                   TIMESTAMP                                   NOT NULL,
    updated_at                   TIMESTAMP,
    created_by                   BIGINT REFERENCES employee (id)             NOT NULL,
    updated_by                   BIGINT REFERENCES employee (id),
    current_currency_id          BIGINT REFERENCES ref_common_reference (id) NOT NULL,
    target_currency_id           BIGINT REFERENCES ref_common_reference (id) NOT NULL,
    sum                          DOUBLE PRECISION                            NOT NULL,
    exchange_rate                DOUBLE PRECISION,
    result_sum                   DOUBLE PRECISION,
    current_bank_requisites_id   BIGINT references bank_requisites (id),
    current_crypto_requisites_id BIGINT references crypto_requisites (id),
    target_bank_requisites_id    BIGINT references bank_requisites (id),
    target_crypto_requisites_id  BIGINT references crypto_requisites (id),
    type                         varchar(255),
    market_rate                  BOOLEAN                                     NOT NULL,
    status_id                    BIGINT references ref_common_reference (id) not null,
    current_is_crypto            BOOLEAN                                     NOT NULL,
    target_is_crypto             BOOLEAN                                     NOT NULL,
    reverse_exchange_rate        BOOLEAN                                     NOT NULL
);

CREATE TABLE IF NOT EXISTS conversion_aud AS TABLE conversion;

ALTER TABLE conversion_aud
    ADD COLUMN IF NOT EXISTS revtype SMALLINT,
    ADD COLUMN IF NOT EXISTS rev     BIGINT REFERENCES revision (id);

alter table history
    add column conversion_id BIGINT references conversion (id);