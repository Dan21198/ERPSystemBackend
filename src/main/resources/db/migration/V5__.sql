ALTER TABLE employee
    ADD user_defined_id VARCHAR(255);

ALTER TABLE employee
    ADD CONSTRAINT uc_employee_userdefinedid UNIQUE (user_defined_id);