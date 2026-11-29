-- Vložení tarifů - updated to use created_by = 6 (User01@mail.com)
INSERT INTO tariff (id, wage_class, position_title, wage_tariff, valid_from, valid_to, created_by)
VALUES (101, 3, 'Referent I.', 20700.00, '2023-06-01', '2024-08-31', 6),
       (102, 4, 'Referent II.', 22800.00, '2023-06-01', '2024-08-31', 6),
       (103, 5, 'Manažer I.', 25600.00, '2023-06-01', '2024-08-31', 6),
       (104, 5, 'Specialista I.', 25600.00, '2023-06-01', '2024-08-31', 6),
       (105, 6, 'Manažer II.', 30000.00, '2023-06-01', '2024-08-31', 6),
       (106, 6, 'Specialista II.', 30000.00, '2023-06-01', '2024-08-31', 6),
       (107, 3, 'Referent I.', 22300.00, '2024-09-01', '2099-12-31', 6),
       (108, 4, 'Referent II.', 23800.00, '2024-09-01', '2099-12-31', 6),
       (109, 5, 'Manažer I.', 26600.00, '2024-09-01', '2099-12-31', 6),
       (110, 5, 'Specialista I.', 26600.00, '2024-09-01', '2099-12-31', 6),
       (111, 6, 'Manažer II.', 31000.00, '2024-09-01', '2099-12-31', 6),
       (112, 6, 'Specialista II.', 31000.00, '2024-09-01', '2099-12-31', 6);

-- Vložení projektů
INSERT INTO project (id, project_code, project_name, project_status, project_start, project_end)
VALUES (101, 'CZ.02.02.01/00/23_022/0008796', 'PAC', 'IN_PROGRESS', '2024-06-01', '2028-12-31'),
       (102, 'OUKI', 'OUKI', 'NOT_STARTED', '2025-01-01', '2027-06-30'),
       (103, 'NPO_OU_MSMT-2120/2024-4', 'KORAL', 'IN_PROGRESS', '2023-07-01', '2027-12-31');

-- Vložení pozic - updated to use created_by = 6
INSERT INTO position (id, name, project_id, start_date, end_date, allocated_time_percentage, created_by)
VALUES (101, 'Projektový manažer', 101, '2024-06-01', '2028-12-31', 70, 6),
       (102, 'Finanční manažer', 101, '2024-06-01', '2028-12-31', 80, 6),
       (103, 'Administrativní pracovník', 101, '2024-11-01', '2028-12-31', 60, 6),
       (104, 'Projektový manažer', 102, '2025-01-01', '2027-06-30', 50, 6),
       (105, 'Finanční manažer', 102, '2025-01-01', '2027-06-30', 50, 6),
       (106, 'Administrativní pracovník', 102, '2025-01-01', '2027-06-30', 50, 6),
       (107, 'Koordinátor', 103, '2023-07-01', '2027-12-31', 70, 6),
       (108, 'Administrativní pracovník', 103, '2023-07-01', '2027-12-31', 30, 6);

-- Vložení zaměstnanců - updated to use created_by = 6
INSERT INTO employee (id, first_name, last_name, title_before_name, title_after_name, contract_start, contract_end,
                      workload_percentage, gross_salary, created_by)
VALUES (101, 'Adam', 'Jasný', 'Ing.', null, '2010-01-01', null, 100.0, 41600.00, 6),
       (102, 'Cyril', 'Novák', 'Mgr.', null, '2022-01-02', '2024-12-31', 100.0, 42600.00, 6),
       (103, 'Markéta', 'Stará', 'Mgr.', null, '2021-01-01', '2024-12-31', 80.0, 43800.00, 6),
       (104, 'Eliška', 'Brzobohatá', 'Ing.', null, '2011-06-15', null, 100.0, 42600.00, 6),
       (105, 'Anna', 'Pilná', 'Ing.', null, '2020-03-01', '2026-02-28', 100.0, 41100.00, 6),
       (106, 'Ondřej', 'Chudý', 'Mgr.', null, '2019-08-01', null, 100.0, 40600.00, 6),
       (107, 'Kristýna', 'Nevědomá', 'Bc.', null, '2010-05-01', null, 100.0, 37800.00, 6),
       (108, 'Valérie', 'Ochotná', null, null, '2024-09-01', '2025-08-31', 70.0, 29660.00, 6),
       (109, 'Marie', 'Koutná Najatá', 'Bc.', null, '2023-01-02', '2025-12-31', 100.0, 36300.00, 6),
       (110, 'Jiří', 'Sekera', 'Mgr.', null, '2018-01-01', null, 100.0, 40600.00, 6);

-- Vložení přiřazení (assignments) - updated to use created_by = 6
INSERT INTO assignment (id, employee_id, position_id, tariff_id, start_date, end_date, allocated_time_percentage,
                        position_name, active, created_by)
VALUES (101, 101, 101, 109, '2024-06-01', null, 100, 'Projektový manažer', true, 6),
       (102, 102, 101, 109, '2024-06-01', '2024-12-31', 100, 'Projektový manažer', true, 6),
       (103, 103, 107, 111, '2023-07-01', '2024-12-31', 80, 'Projektový manažer', true, 6),
       (104, 104, 102, 109, '2024-06-01', null, 100, 'Finanční manažer', true, 6),
       (105, 105, 101, 109, '2024-06-01', '2026-02-28', 100, 'Projektový manažer', true, 6),
       (106, 106, 102, 109, '2024-06-01', null, 100, 'Finanční manažer', true, 6),
       (107, 107, 108, 108, '2023-07-01', null, 100, 'Administrativní pracovník', true, 6),
       (108, 108, 108, 108, '2024-09-01', '2025-08-31', 70, 'Administrativní pracovník', true, 6),
       (109, 109, 108, 108, '2023-07-01', '2025-12-31', 100, 'Administrativní pracovník', true, 6),
       (110, 110, 102, 109, '2024-06-01', null, 100, 'Finanční manažer', true, 6);

-- Vložení uživatelů do projektů (many-to-many vztah)
INSERT INTO user_project (user_id, project_id)
VALUES (6, 101),
       (6, 102),
       (6, 103);

-- Vložení kontraktů/zakázek - updated to use created_by = 6
INSERT INTO contract (id, order_number, workplace_number, source, type, order_name, available_amount, duration_from,
                      duration_to, project_id, created_by)
VALUES (101, '3306', '90430', '1330', '11528', 'PAC', 1000000.00, '2024-06-01', '2028-12-31', 101, 6),
       (102, '3306', '90430', '1100', '11528', 'PAC', 750000.00, '2024-06-01', '2028-12-31', 101, 6),
       (103, '3399', '90430', '1330', '11805', 'OUKI', 850000.00, '2025-01-01', '2027-06-30', 102, 6),
       (104, '0001', '90430', '1100', '10000', 'CRI', 600000.00, '2024-01-01', '2024-12-31', null, 6),
       (105, '3804', '90430', '1330', '12529', 'KORAL', 1200000.00, '2024-06-01', '2028-12-31', 103, 6);

-- Vložení výkonových bonusů - updated to use created_by = 6
INSERT INTO performance_bonus (id, amount, performance_bonus_eligibility_date, is_active, assignment_id, created_by)
VALUES (101, 15000.00, '2024-12-31', true, 101, 6),
       (102, 16000.00, '2024-12-31', true, 102, 6),
       (103, 19000.00, '2024-12-31', true, 103, 6),
       (104, 16000.00, '2024-12-31', true, 104, 6),
       (105, 14500.00, '2024-12-31', true, 105, 6),
       (106, 14000.00, '2024-12-31', true, 106, 6),
       (107, 14000.00, '2024-12-31', true, 107, 6),
       (108, 13000.00, '2025-08-31', true, 108, 6),
       (109, 12500.00, '2025-12-31', true, 109, 6),
       (110, 14000.00, '2024-12-31', true, 110, 6);