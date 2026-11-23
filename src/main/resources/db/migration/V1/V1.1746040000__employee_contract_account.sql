ALTER TABLE employee
    ADD COLUMN IF NOT EXISTS contract_number varchar(50),
    ADD COLUMN IF NOT EXISTS personal_account_number varchar(50);

ALTER TABLE employee_aud
    ADD COLUMN IF NOT EXISTS contract_number varchar(50),
    ADD COLUMN IF NOT EXISTS personal_account_number varchar(50);
