CREATE TABLE employess_audit(
    id BIGINT not null auto_increment,
    name VARCHAR(100),
    old_name VARCHAR(100),
    salary decimal(10,2) ,
    old_salary decimal(10,2) ,
    birthday TIMESTAMP,
    old_birthday TIMESTAMP,
    operation CHAR(1),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY(id)
)