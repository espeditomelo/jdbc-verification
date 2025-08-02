package br.com.dio.persistense.entity;

import br.com.dio.persistense.ConnectionUtil;
import com.mysql.cj.jdbc.StatementImpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ContactDAO {

    public void insert(final ContactEntity contactEntity){

        try(Connection conn = ConnectionUtil.getConnection();
            PreparedStatement preparedStatement = conn.prepareStatement(
                    "INSERT INTO contact (description, type, id_employee) VALUES(?, ?, ?);"
            )
        ){
            preparedStatement.setString(1, contactEntity.getDescription());
            preparedStatement.setString(2, contactEntity.getType());
            preparedStatement.setLong(3, contactEntity.getEmployeeEntity().getId());
            preparedStatement.executeUpdate();
            if(preparedStatement instanceof StatementImpl impl){
                contactEntity.setId(impl.getLastInsertID());
            }

        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public List<ContactEntity> findContactsByEmployeeId(final long employeeId){
        List<ContactEntity> contacts = new ArrayList<>();
        try(Connection conn = ConnectionUtil.getConnection();
            PreparedStatement preparedStatement = conn.prepareStatement(
                    "select c.id, c.description, c.type, c.id_employee from contact c where c.id_employee = ?;")
        ){
            preparedStatement.setLong(1, employeeId);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                do {
                    ContactEntity contactEntity = new ContactEntity();
                    contactEntity.setId(resultSet.getLong("c.id"));
                    contactEntity.setDescription(resultSet.getString("c.description"));
                    contactEntity.setType(resultSet.getString("c.type"));
                    contacts.add(contactEntity);
                } while (resultSet.next());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return contacts;
    }
}
