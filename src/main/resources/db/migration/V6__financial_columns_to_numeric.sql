ALTER TABLE employee
    ALTER COLUMN gross_salary TYPE NUMERIC(19, 2) USING gross_salary::NUMERIC(19, 2);

ALTER TABLE tariff
    ALTER COLUMN wage_tariff TYPE NUMERIC(19, 2) USING wage_tariff::NUMERIC(19, 2);

ALTER TABLE performance_bonus
    ALTER COLUMN amount TYPE NUMERIC(19, 2) USING amount::NUMERIC(19, 2);

ALTER TABLE contract
    ALTER COLUMN available_amount TYPE NUMERIC(19, 2) USING available_amount::NUMERIC(19, 2);

ALTER TABLE position
    ALTER COLUMN total_amount_spent TYPE NUMERIC(19, 2) USING total_amount_spent::NUMERIC(19, 2),
    ALTER COLUMN allowed_spent_amount TYPE NUMERIC(19, 2) USING allowed_spent_amount::NUMERIC(19, 2);

ALTER TABLE project
    ALTER COLUMN total_amount_spent TYPE NUMERIC(19, 2) USING total_amount_spent::NUMERIC(19, 2),
    ALTER COLUMN total_amount_allocated TYPE NUMERIC(19, 2) USING total_amount_allocated::NUMERIC(19, 2);
