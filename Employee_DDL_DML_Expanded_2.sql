/*
 * Employee_DDL_DML_Expanded_2.sql
 *
 * All-inclusive, from-scratch setup script for the 'spring-boot-basics' example app.
 *
 * It rebuilds everything the app expects (see application.properties):
 *   - Database : trng2499
 *   - User     : joe / password   (gets privileges through 'admin_role')
 *   - Schema   : examples
 *   - Tables   : examples.employees, examples.employeePaychecks, examples.employeeLogin
 *
 * HOW TO RUN:
 *   1. Connect as a superuser (e.g. 'postgres').
 *   2. If the 'trng2499' database does not exist yet, run STEP 0 on its own
 *      (while connected to the default 'postgres' database), then reconnect
 *      to 'trng2499'.
 *   3. While connected to 'trng2499', run the rest of this script (STEP 1 onward).
 *
 * WARNING: STEP 2 DROPS the entire 'examples' schema (CASCADE), and any other
 *          tables/data from earlier SQL lessons in that schema go with it.
 *
 * The employee data matches the end state of the earlier SQL lessons
 * (examples/sql/001 - 012):
 *   - 'Bill' (1010) was deleted in 002_DML, 'RevWorker_1' (1010) was added in 005_TCL
 *   - Joseph's salary went NULL -> 100000 (002_DML) -> 110000 (10% raise in 012_PLSQL)
 *   - 'Rob' (2000) was added through the emp_id sequence + trigger in 012_PLSQL
 */


-- =====================================================================
-- STEP 0: Create the database (ONLY if it does not exist yet)
--         CREATE DATABASE cannot run inside a transaction block, so run
--         this line by itself, then connect to trng2499 for the rest.
-- =====================================================================
-- CREATE DATABASE trng2499;


-- =====================================================================
-- STEP 1: User and role (from 004_DCL_employees.sql)
--         Wrapped in DO blocks so the script can be re-run safely.
-- =====================================================================
DO $$
BEGIN
	IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'joe') THEN
		CREATE USER joe WITH PASSWORD 'password';
	END IF;
	IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'admin_role') THEN
		CREATE ROLE admin_role;
	END IF;
END $$;

GRANT admin_role TO joe;


-- =====================================================================
-- STEP 2: Schema (from 001_DDL_employee.sql)
-- =====================================================================
DROP SCHEMA IF EXISTS examples CASCADE;
CREATE SCHEMA examples;


-- =====================================================================
-- STEP 3: Employees table + data (from 001_DDL / 002_DML / 005_TCL / 012_PLSQL)
-- =====================================================================
CREATE TABLE examples.employees (
	emp_id INTEGER,
	emp_name VARCHAR(200),
	emp_title VARCHAR(100)
);

ALTER TABLE examples.employees
ADD COLUMN emp_salary DECIMAL;

INSERT INTO examples.employees VALUES (1000,'Joseph','CEO',110000.00);
INSERT INTO examples.employees VALUES (1001,'Bin','Developer',120000.00);
INSERT INTO examples.employees VALUES (1002,'Dan','Tester',123000.00);
INSERT INTO examples.employees VALUES (1003,'Emmanuel','Developer',168000.00);
INSERT INTO examples.employees VALUES (1004,'Jacob','Tester',195000.00);
INSERT INTO examples.employees VALUES (1005,'Jessica','Developer',199000.00);
INSERT INTO examples.employees VALUES (1006,'Steve','Developer',97000.00);
INSERT INTO examples.employees VALUES (1007,'Maggie','Tester',88000.00);
INSERT INTO examples.employees VALUES (1008,'Quincy','Developer',86000.00);
INSERT INTO examples.employees VALUES (1009,'Leslie','Tester',151000.00);
INSERT INTO examples.employees VALUES (1010,'RevWorker_1','Developer',150000.00);

-- Sequence + trigger from 012_PLSQL_employee.sql: an INSERT with no emp_id
-- gets the next value from the sequence (starting at 2000)
CREATE SEQUENCE IF NOT EXISTS examples.emp_id_seq START WITH 2000 INCREMENT BY 1;

CREATE OR REPLACE FUNCTION examples.emp_id_func()
	RETURNS TRIGGER AS
$$ BEGIN
	IF NEW.emp_id IS NULL THEN
		NEW.emp_id:=NEXTVAL('examples.emp_id_seq');
	END IF;
	RETURN NEW;
END;
$$ LANGUAGE PLPGSQL;

CREATE TRIGGER emp_id_trig
BEFORE INSERT ON examples.employees
FOR EACH ROW
EXECUTE FUNCTION examples.emp_id_func();

-- Rob receives emp_id 2000 from the trigger/sequence
INSERT INTO examples.employees (emp_name, emp_title, emp_salary) VALUES ('Rob', 'Developer', 97000);


-- =====================================================================
-- STEP 4: Contents of Employee_DDL_DML_Expanded.sql (unchanged)
-- =====================================================================

-- Adding a Primary key to our first created Table
ALTER TABLE examples.employees ADD PRIMARY KEY (emp_id);

--  Adding a 'Paychecks' table that will hold a lot of data
CREATE TABLE examples.employeePaychecks (
	PaycheckId SERIAL PRIMARY KEY,
	EmpId INTEGER REFERENCES examples.employees(emp_id),
	PayFromDate DATE NOT NULL,
	PayToDate DATE NOT NULL,
	HoursWorked NUMERIC (6, 2) NOT NULL,
	GrossPay NUMERIC (10, 2) NOT NULL,
	TotalDeductions NUMERIC(10, 2) NOT NULL,
	NetPay NUMERIC(10, 2) NOT NULL
);

-- Adding a Login table for Authentication / Authorization Examples
CREATE TABLE examples.employeeLogin (
	LoginId SERIAL PRIMARY KEY,
	EmpId INTEGER REFERENCES examples.employees(emp_id),
	Username VARCHAR(100) NOT NULL UNIQUE,
	Password VARCHAR(255) NOT NULL,
	Role VARCHAR(50) NOT NULL DEFAULT 'ROLE_EMPLOYEE',
	Enabled BOOLEAN NOT NULL DEFAULT TRUE
);

-- DML into Login Table
INSERT INTO examples.employeeLogin
    (EmpId, Username, Password, Role, Enabled)
VALUES
    (1000, 'joseph', '$2a$10$.r.sONy.NZP5/bDbDmLODeOP9avwjf9GrrHRzMYhZAqOYqcuAqssy', 'ROLE_ADMIN', TRUE),
    (1007, 'maggie', '$2a$10$p3Io.B9k8LunekbuBK9XmOI8VR273vSaALfWVcF8IuQF4yUReU4nO', 'ROLE_EMPLOYEE', TRUE),
    (1005, 'jessica', '$2a$10$J3n5UxaNBwjWGN3uBAJwIej.69ho/SVBUMYXHrmNZUlrhJdrKArY2', 'ROLE_MANAGER', TRUE);
-- joseph | password = 'admin123'
-- maggie | password = 'employee123'
-- jessica | password = 'manager123'

-- DML into Paychecks Table
INSERT INTO examples.employeePaychecks
    (EmpId, PayFromDate, PayToDate, HoursWorked,
     GrossPay, TotalDeductions, NetPay)
VALUES
-- Joseph - EmpId 1000 | Annual Salary: $110,000
(1000, '2026-06-07', '2026-06-20', 80.00, 4230.77, 1057.69, 3173.08),
(1000, '2026-06-21', '2026-07-04', 80.00, 4230.77, 1057.69, 3173.08),
(1000, '2026-07-05', '2026-07-18', 80.00, 4230.77, 1057.69, 3173.08),
(1000, '2026-07-19', '2026-08-01', 80.00, 4230.77, 1057.69, 3173.08),
(1000, '2026-08-02', '2026-08-15', 80.00, 4230.77, 1057.69, 3173.08),

-- Bin - EmpId 1001 | Annual Salary: $120,000
(1001, '2026-07-05', '2026-07-18', 80.00, 4615.38, 1153.85, 3461.53),
(1001, '2026-07-19', '2026-08-01', 76.00, 4384.62, 1096.15, 3288.47),
(1001, '2026-08-02', '2026-08-15', 80.00, 4615.38, 1153.85, 3461.53),

-- Dan - EmpId 1002 | Annual Salary: $123,000
(1002, '2026-07-05', '2026-07-18', 80.00, 4730.77, 1182.69, 3548.08),
(1002, '2026-07-19', '2026-08-01', 80.00, 4730.77, 1182.69, 3548.08),
(1002, '2026-08-02', '2026-08-15', 80.00, 4730.77, 1182.69, 3548.08),

-- Emmanuel - EmpId 1003 | Annual Salary: $168,000
(1003, '2026-07-05', '2026-07-18', 68.00, 5492.31, 1373.08, 4119.23),
(1003, '2026-07-19', '2026-08-01', 80.00, 6461.54, 1615.38, 4846.16),
(1003, '2026-08-02', '2026-08-15', 80.00, 6461.54, 1615.38, 4846.16),

-- Jacob - EmpId 1004 | Annual Salary: $195,000
(1004, '2026-07-05', '2026-07-18', 80.00, 7500.00, 1875.00, 5625.00),
(1004, '2026-07-19', '2026-08-01', 80.00, 7500.00, 1875.00, 5625.00),
(1004, '2026-08-02', '2026-08-15', 80.00, 7500.00, 1875.00, 5625.00),

-- Jessica - EmpId 1005 | Annual Salary: $199,000
(1005, '2026-06-07', '2026-06-20', 80.00, 7653.85, 1913.46, 5740.39),
(1005, '2026-06-21', '2026-07-04', 80.00, 7653.85, 1913.46, 5740.39),
(1005, '2026-07-05', '2026-07-18', 80.00, 7653.85, 1913.46, 5740.39),
(1005, '2026-07-19', '2026-08-01', 80.00, 7653.85, 1913.46, 5740.39),
(1005, '2026-08-02', '2026-08-15', 80.00, 7653.85, 1913.46, 5740.39),

-- Steve - EmpId 1006 | Annual Salary: $97,000
(1006, '2026-07-05', '2026-07-18', 80.00, 3730.77, 932.69, 2798.08),
(1006, '2026-07-19', '2026-08-01', 80.00, 3730.77, 932.69, 2798.08),
(1006, '2026-08-02', '2026-08-15', 72.00, 3357.69, 839.42, 2518.27),

-- Maggie - EmpId 1007 | Annual Salary: $88,000
(1007, '2026-06-07', '2026-06-20', 80.00, 3384.62, 846.15, 2538.47),
(1007, '2026-06-21', '2026-07-04', 80.00, 3384.62, 846.15, 2538.47),
(1007, '2026-07-05', '2026-07-18', 80.00, 3384.62, 846.15, 2538.47),
(1007, '2026-07-19', '2026-08-01', 80.00, 3384.62, 846.15, 2538.47),
(1007, '2026-08-02', '2026-08-15', 80.00, 3384.62, 846.15, 2538.47),

-- Quincy - EmpId 1008 | Annual Salary: $86,000
(1008, '2026-07-05', '2026-07-18', 80.00, 3307.69, 826.92, 2480.77),
(1008, '2026-07-19', '2026-08-01', 80.00, 3307.69, 826.92, 2480.77),
(1008, '2026-08-02', '2026-08-15', 80.00, 3307.69, 826.92, 2480.77),

-- Leslie - EmpId 1009 | Annual Salary: $151,000
(1009, '2026-07-05', '2026-07-18', 80.00, 5807.69, 1451.92, 4355.77),
(1009, '2026-07-19', '2026-08-01', 64.00, 4646.15, 1161.54, 3484.61),
(1009, '2026-08-02', '2026-08-15', 80.00, 5807.69, 1451.92, 4355.77),

-- RevWorker_1 - EmpId 1010 | Annual Salary: $150,000
(1010, '2026-07-05', '2026-07-18', 80.00, 5769.23, 1442.31, 4326.92),
(1010, '2026-07-19', '2026-08-01', 80.00, 5769.23, 1442.31, 4326.92),
(1010, '2026-08-02', '2026-08-15', 80.00, 5769.23, 1442.31, 4326.92),

-- Rob - EmpId 2000 | Annual Salary: $97,000
(2000, '2026-07-05', '2026-07-18', 74.00, 3450.96, 862.74, 2588.22),
(2000, '2026-07-19', '2026-08-01', 80.00, 3730.77, 932.69, 2798.08);

-- DCL for login 'joe' to support new tables in our APP
-- NOTE: these are the same DCL commands used before,
-- but we must re-run them for the new tables
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA examples TO admin_role;
GRANT ALL PRIVILEGES ON SCHEMA examples to admin_role;
GRANT USAGE ON ALL SEQUENCES IN SCHEMA examples TO admin_role;


-- =====================================================================
-- STEP 5: Extra privileges
-- =====================================================================
-- 'joe' needs EXECUTE on the trigger function to INSERT into employees without an emp_id
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA examples TO admin_role;
-- Sequence privileges for the SERIAL columns and emp_id_seq
GRANT USAGE, SELECT, UPDATE ON ALL SEQUENCES IN SCHEMA examples TO admin_role;


-- =====================================================================
-- STEP 6: Check the results
-- =====================================================================
SELECT * FROM examples.employees ORDER BY emp_id;          -- 12 rows
SELECT COUNT(*) AS paycheck_count FROM examples.employeePaychecks;  -- 41 rows
SELECT * FROM examples.employeeLogin;                      -- 3 rows
