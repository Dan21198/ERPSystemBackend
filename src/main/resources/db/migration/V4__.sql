ALTER TABLE project
    ALTER COLUMN project_start DROP NOT NULL;

ALTER TABLE project
    DROP CONSTRAINT IF EXISTS project_project_status_check;

ALTER TABLE project
    ADD CONSTRAINT project_project_status_check
        CHECK (project_status IN ('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED', 'SUSTAINABILITY'));