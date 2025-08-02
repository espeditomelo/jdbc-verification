CREATE TABLE contact (
    id BIGINT NOT NULL AUTO_INCREMENT,
    description VARCHAR(50) NOT NULL,
    type VARCHAR(30) NOT NULL,
    id_employee BIGINT NOT NULL,
    CONSTRAINT fk_contacts_employee FOREIGN KEY (id_employee) REFERENCES employees(id),
    PRIMARY KEY(id)
)