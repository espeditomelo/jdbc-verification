package br.com.dio.persistense.entity;

import br.com.dio.persistense.ConnectionUtil;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.time.ZoneOffset.UTC;

public class EmployeeAuditDAO {

    public List<EmployeeAuditEntity> findAll(){
        List<EmployeeAuditEntity> listEmployeesAuditEntities = new ArrayList<>();
        try(Connection conn = ConnectionUtil.getConnection();
            Statement stm = conn.createStatement();
        ){
            stm.executeQuery("SELECT * FROM vw_employee_audit");
            ResultSet resultSet = stm.getResultSet();

            while (resultSet.next()){
                Instant birthDayInstant = resultSet.getTimestamp("birthday").toInstant();
                OffsetDateTime birthDay = OffsetDateTime.ofInstant(birthDayInstant, UTC);

                OffsetDateTime oldBirthDay = Optional.ofNullable(resultSet.getTimestamp("old_birthday"))
                                .map(ts -> OffsetDateTime.ofInstant(ts.toInstant(), UTC))
                                        .orElse(null);

                listEmployeesAuditEntities.add(new EmployeeAuditEntity(
                        resultSet.getLong("employee_id"),
                        resultSet.getString("name"),
                        resultSet.getString("old_name"),
                        resultSet.getBigDecimal("salary"),
                        resultSet.getBigDecimal("old_salary"),
                        birthDay,
                        oldBirthDay,
                        OperationEnum.getByDbOperation(resultSet.getString("operation"))

                ));
            }

        } catch(SQLException e){
            e.printStackTrace();
        }
        return listEmployeesAuditEntities;
    }

}
