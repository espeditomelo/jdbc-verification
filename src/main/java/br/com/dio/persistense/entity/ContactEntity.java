package br.com.dio.persistense.entity;

import lombok.Data;

@Data
public class ContactEntity {

    private long id;

    private String description;

    private String type;

    private EmployeeEntity employeeEntity;

}
