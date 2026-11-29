ALTER TABLE performance_bonus
DROP
CONSTRAINT fkjrn00r8w2mint64ehg98ybkgi;

ALTER TABLE performance_bonus
DROP
COLUMN employee_id;

ALTER TABLE performance_bonus
DROP
COLUMN end_date;

ALTER TABLE performance_bonus
DROP
COLUMN start_date;

ALTER TABLE employee
DROP
COLUMN performance_bonus;

ALTER TABLE employee
DROP
COLUMN performance_bonus_eligibility_date;

ALTER TABLE employee
    ALTER COLUMN first_name DROP NOT NULL;

ALTER TABLE employee
    ALTER COLUMN last_name DROP NOT NULL;

ALTER TABLE position
    ALTER COLUMN name DROP NOT NULL;

ALTER TABLE contract
    ALTER COLUMN order_name DROP NOT NULL;

ALTER TABLE contract
    ALTER COLUMN order_number DROP NOT NULL;

ALTER TABLE assignment
    ALTER COLUMN position_name DROP NOT NULL;

ALTER TABLE tariff
    ALTER COLUMN position_title DROP NOT NULL;

ALTER TABLE project
    ALTER COLUMN project_code DROP NOT NULL;

ALTER TABLE project
    ALTER COLUMN project_name DROP NOT NULL;

ALTER TABLE contract
    ALTER COLUMN source DROP NOT NULL;

ALTER TABLE contract
    ALTER COLUMN type DROP NOT NULL;

ALTER TABLE contract
    ALTER COLUMN workplace_number DROP NOT NULL;