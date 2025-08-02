package br.com.dio.persistense.entity;

import br.com.dio.persistense.ConnectionUtil;

import java.sql.*;

import static java.time.ZoneOffset.UTC;

public class AccessDAO {

    public void insert(final long employeeId, final long moduleId){
        try(Connection conn = ConnectionUtil.getConnection()){
            String sql = "INSERT INTO accesses (employee_id, module_id) VALUES (?, ?);";
            try(PreparedStatement preparedStatement = conn.prepareStatement(sql)){
                conn.setAutoCommit(false);
                preparedStatement.setLong(1, employeeId);
                preparedStatement.setLong(2, moduleId);
                preparedStatement.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
