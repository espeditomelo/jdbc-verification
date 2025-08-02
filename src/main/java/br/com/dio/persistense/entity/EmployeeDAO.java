package br.com.dio.persistense.entity;

import br.com.dio.persistense.ConnectionUtil;
import com.mysql.cj.jdbc.StatementImpl;

import java.sql.*;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static java.time.ZoneOffset.UTC;
import static java.util.TimeZone.LONG;

public class EmployeeDAO {

    public static ContactDAO contactDAO = new ContactDAO();
    public static AccessDAO accessDAO = new AccessDAO();

    public void insert(final EmployeeEntity employeeEntity){
        try(Connection conn = ConnectionUtil.getConnection();
            Statement stm = conn.createStatement()
        ){
            String sql = "INSERT INTO employees (name, salary, birthday) VALUES('" +
                    employeeEntity.getName() + "', " +
                    employeeEntity.getSalary().toString() + "," +
                    " '" + formatOffSetDateTime(employeeEntity.getBirthday()) + "' " + ")";
            stm.executeUpdate(sql);
            if(stm instanceof StatementImpl impl){
                employeeEntity.setId(impl.getLastInsertID());
            }
            employeeEntity.getModules()
                    .stream()
                    .map(ModuleEntity::getId)
                    .forEach(m -> accessDAO.insert(employeeEntity.getId(), m));

        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public EmployeeEntity insertWithReturn(final EmployeeEntity employeeEntity){
        try(Connection conn = ConnectionUtil.getConnection()){
            String sql = "INSERT INTO employees (name, salary, birthday) VALUES (?, ?, ?);";
            try(PreparedStatement preparedStatement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
                conn.setAutoCommit(false);
                preparedStatement.setString(1, employeeEntity.getName());
                preparedStatement.setBigDecimal(2, employeeEntity.getSalary());
                Timestamp timestamp = Timestamp.valueOf(employeeEntity.getBirthday().atZoneSimilarLocal(UTC).toLocalDateTime());
                preparedStatement.setTimestamp(3, timestamp);
                preparedStatement.executeUpdate();
                conn.commit();
                try(ResultSet resultSet = preparedStatement.getGeneratedKeys()){
                    if(resultSet.next()){
                        employeeEntity.setId(resultSet.getLong(1));
                    }
                } catch (Exception e){
                    e.printStackTrace();
                }
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return employeeEntity;
    }

    public void insertBatch(final List<EmployeeEntity> employeeEntities){
        try(Connection conn = ConnectionUtil.getConnection()){
            String sql = "INSERT INTO employees (name, salary, birthday) VALUES (?, ?, ?);";
            try(PreparedStatement preparedStatement = conn.prepareStatement(sql)){
                conn.setAutoCommit(false);
                for(int i = 0; i < employeeEntities.size(); i++){
                    preparedStatement.setString(1, employeeEntities.get(i).getName());
                    preparedStatement.setBigDecimal(2, employeeEntities.get(i).getSalary());
                    Timestamp timestamp = Timestamp.valueOf(employeeEntities.get(i).getBirthday().atZoneSimilarLocal(UTC).toLocalDateTime());
                    preparedStatement.setTimestamp(3, timestamp);
                    preparedStatement.addBatch();
                    if(i % 10 == 0 || i == employeeEntities.size() -1) preparedStatement.executeBatch();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void insertWithProcedure(final EmployeeEntity employeeEntity){
        try(Connection conn = ConnectionUtil.getConnection();
            CallableStatement callableStatement = conn.prepareCall("call sp_insert_employee(?, ?, ?, ?);");
        ){
            callableStatement.registerOutParameter(1, LONG);
            callableStatement.setString(2, employeeEntity.getName());
            callableStatement.setBigDecimal(3, employeeEntity.getSalary());
            callableStatement.setTimestamp(4,
                    Timestamp.valueOf(employeeEntity.getBirthday().atZoneSimilarLocal(UTC).toLocalDateTime())
                    );
            callableStatement.execute();
            employeeEntity.setId(callableStatement.getLong(1));
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public void update(final long id, final EmployeeEntity employeeEntity){
        EmployeeEntity employeeEntityToUpdate = new EmployeeEntity();
        employeeEntityToUpdate = findById(id);
        if(employeeEntityToUpdate != null){
            try(Connection conn = ConnectionUtil.getConnection();
                Statement stm = conn.createStatement()
            ){
                String nameToUpdate = employeeEntity.getName();
                String salaryToUpdate = employeeEntity.getSalary().toString();
                OffsetDateTime birthdayToUpdate = employeeEntity.getBirthday();
                String sql = "UPDATE employees SET name = '" + nameToUpdate + "' , salary = " + salaryToUpdate +
                        " , birthday = '" + formatOffSetDateTime(birthdayToUpdate) +
                        "' WHERE id = " + id + ";";
                System.out.println(sql);
                stm.executeUpdate(sql);
            }catch (SQLException e){
                e.printStackTrace();
            }
        }
    }

    public void delete(final long id){
        EmployeeEntity employeeEntityToDelete = new EmployeeEntity();
        employeeEntityToDelete = findById(id);
        if(employeeEntityToDelete != null){
            try(Connection conn = ConnectionUtil.getConnection();
                Statement stm = conn.createStatement()
            ){
                String sql = "DELETE from employees WHERE id = " + id + ";";
                System.out.println(sql);
                stm.executeUpdate(sql);
            }catch (SQLException e){
                e.printStackTrace();
            }
        }
    }

    public List<EmployeeEntity> findAll(){
        List<EmployeeEntity> listEmployees = new ArrayList<>();
        try(Connection conn = ConnectionUtil.getConnection();
            Statement stm = conn.createStatement();
        ){
            String sql = "SELECT id, name, salary, birthday FROM employees";
            ResultSet resultSet = stm.executeQuery(sql);
            while (resultSet.next()){
                EmployeeEntity employeeEntity = new EmployeeEntity();
                employeeEntity.setId(resultSet.getLong("id"));
                employeeEntity.setName(resultSet.getString("name"));
                employeeEntity.setSalary(resultSet.getBigDecimal("salary"));
                var birthDayInstant = resultSet.getTimestamp("birthday").toInstant();
                var birthDay = OffsetDateTime.ofInstant(birthDayInstant, UTC);
                employeeEntity.setBirthday(birthDay);
                listEmployees.add(employeeEntity);
            }
        } catch(SQLException e){
            e.printStackTrace();
        }
        return listEmployees;
    }

    public List<EmployeeEntity> findAllWithContacts(){
        List<EmployeeEntity> listEmployees = new ArrayList<>();
        try(Connection conn = ConnectionUtil.getConnection();
            Statement stm = conn.createStatement();
        ){
            String sql = "SELECT e.id, e.name, e.salary, e.birthday FROM employees e";
            ResultSet resultSet = stm.executeQuery(sql);
            while (resultSet.next()){
                EmployeeEntity employeeEntity = new EmployeeEntity();
                employeeEntity.setId(resultSet.getLong("e.id"));
                employeeEntity.setName(resultSet.getString("e.name"));
                employeeEntity.setSalary(resultSet.getBigDecimal("e.salary"));
                var birthDayInstant = resultSet.getTimestamp("e.birthday").toInstant();
                var birthDay = OffsetDateTime.ofInstant(birthDayInstant, UTC);
                employeeEntity.setBirthday(birthDay);
                employeeEntity.setContacts(contactDAO.findContactsByEmployeeId(resultSet.getLong("e.id")));
                listEmployees.add(employeeEntity);
            }
        } catch(SQLException e){
            e.printStackTrace();
        }
        return listEmployees;
    }

    public EmployeeEntity findById(long id){
        var employeeEntity = new EmployeeEntity();
        try(Connection conn = ConnectionUtil.getConnection();
            Statement stm = conn.createStatement();
                ){
            String sql = "SELECT id, name, salary, birthday FROM employees WHERE id = " + id;
            ResultSet resultSet = stm.executeQuery(sql);
            if(resultSet.next()){
                employeeEntity.setId(resultSet.getLong("id"));
                employeeEntity.setName(resultSet.getString("name"));
                employeeEntity.setSalary(resultSet.getBigDecimal("salary"));
                var birthDayInstant = resultSet.getTimestamp("birthday").toInstant();
                var birthDay = OffsetDateTime.ofInstant(birthDayInstant, UTC);
                employeeEntity.setBirthday(birthDay);
                return employeeEntity;
            }
        } catch(SQLException e){
            e.printStackTrace();
        }
        return null;
    }

    public EmployeeEntity findByIdWithContact(long id){
        var employeeEntity = new EmployeeEntity();

        try(Connection conn = ConnectionUtil.getConnection();
            Statement stm = conn.createStatement();
        ){
            String sql = "SELECT e.id, e.name, e.salary, e.birthday, c.id, c.description, c.`type`\n" +
                    " FROM employees e left join contact c \n" +
                    " on e.id = c.id_employee\n" +
                    " WHERE e.id = " + id;
            ResultSet resultSet = stm.executeQuery(sql);
            if(resultSet.next()){
                employeeEntity.setId(resultSet.getLong("e.id"));
                employeeEntity.setName(resultSet.getString("e.name"));
                employeeEntity.setSalary(resultSet.getBigDecimal("e.salary"));
                var birthDayInstant = resultSet.getTimestamp("e.birthday").toInstant();
                var birthDay = OffsetDateTime.ofInstant(birthDayInstant, UTC);
                employeeEntity.setBirthday(birthDay);
                employeeEntity.setContacts(new ArrayList<>());
                do {
                    ContactEntity contactEntity = new ContactEntity();
                    contactEntity.setId(resultSet.getLong("c.id"));
                    contactEntity.setDescription(resultSet.getString("c.description"));
                    contactEntity.setType(resultSet.getString("c.type"));
                    employeeEntity.getContacts().add(contactEntity);
                } while (resultSet.next());

            }
        } catch(SQLException e){
            e.printStackTrace();
        }
        return employeeEntity;
    }

    public String formatOffSetDateTime(final OffsetDateTime offsetDateTime){
        var utcDateTime = offsetDateTime.withOffsetSameInstant(UTC);
        return utcDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }


}
