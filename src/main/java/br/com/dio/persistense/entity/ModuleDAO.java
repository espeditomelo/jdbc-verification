package br.com.dio.persistense.entity;

import br.com.dio.persistense.ConnectionUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static java.time.ZoneOffset.UTC;

public class ModuleDAO {
    public List<ModuleEntity> findAll(){
        List<ModuleEntity> listModules = new ArrayList<>();
        String sql = "select m.id module_id,\n" +
                " \t   m.name module_name,\n" +
                " \t   e.id employee_id,\n" +
                " \t   e.name employee_name,\n" +
                " \t   e.salary employee_salary,\n" +
                " \t   e.birthday employee_birthday\n" +
                "from modules m \n" +
                "\t inner join accesses a \n" +
                "\t on a.module_id = m.id\n" +
                "    inner join employees e \n" +
                "    on e.id = a.employee_id  \n" +
                " order by m.id";
        try(Connection conn = ConnectionUtil.getConnection();
            PreparedStatement pstm = conn.prepareStatement(sql);
        ){
            ResultSet resultSet = pstm.executeQuery(sql);
            boolean hasNext = resultSet.next();
            while (hasNext){
                ModuleEntity moduleEntity = new ModuleEntity();
                moduleEntity.setId(resultSet.getLong("module_id"));
                moduleEntity.setName(resultSet.getString("module_name"));
                moduleEntity.setEmployees(new ArrayList<>());
                while((hasNext) && (moduleEntity.getId() == resultSet.getLong("module_id"))) {
                    EmployeeEntity employeeEntity = new EmployeeEntity();
                    employeeEntity.setId(resultSet.getLong("employee_id"));
                    employeeEntity.setName(resultSet.getString("employee_name"));
                    employeeEntity.setSalary(resultSet.getBigDecimal("employee_salary"));
                    var birthDayInstant = resultSet.getTimestamp("employee_birthday").toInstant();
                    var birthDay = OffsetDateTime.ofInstant(birthDayInstant, UTC);
                    employeeEntity.setBirthday(birthDay);
                    moduleEntity.getEmployees().add(employeeEntity);
                    hasNext = resultSet.next();
                }
                listModules.add(moduleEntity);
            }
        } catch(SQLException e){
            e.printStackTrace();
        }
        return listModules;
    }

}
