CREATE VIEW vw_employee_audit AS
    SELECT  employee_id,
            name,
            old_name,
            salary,
            old_salary,
            birthday,
            old_birthday,
            operation
        FROM employess_audit
        ORDER BY created_at;