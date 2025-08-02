CREATE TABLE employee_modules (
    employee_id BIGINT not null,
    module_id BIGINT not null,
    PRIMARY KEY(employee_id, module_id)
)