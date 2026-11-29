ALTER TABLE assignment
    ADD created_by BIGINT;

ALTER TABLE contract
    ADD created_by BIGINT;

ALTER TABLE performance_bonus
    ADD created_by BIGINT;

ALTER TABLE position
    ADD created_by BIGINT;

ALTER TABLE tariff
    ADD created_by BIGINT;

ALTER TABLE assignment
    ADD CONSTRAINT FK_ASSIGNMENT_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES app_user (id);

ALTER TABLE contract
    ADD CONSTRAINT FK_CONTRACT_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES app_user (id);

ALTER TABLE performance_bonus
    ADD CONSTRAINT FK_PERFORMANCEBONUS_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES app_user (id);

ALTER TABLE position
    ADD CONSTRAINT FK_POSITION_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES app_user (id);

ALTER TABLE tariff
    ADD CONSTRAINT FK_TARIFF_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES app_user (id);